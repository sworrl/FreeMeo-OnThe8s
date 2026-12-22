#!/usr/bin/env python3
"""
Voice clip generator v4 — On the 8's complete clip library.
Allen Jackson voice via hfc_male Piper base + RVC conversion.

New in v4:
- Fixed current_intro (no "in your area")
- number/0-999 for arbitrary number reading
- letter/A-Z for Amber Alert license plates
- digit/0-9 for individual digit readout
- hazard/ types for EAS alerts
- eas/ action phrases
- aqi/ categories
- pollen/ types + levels
- forecast_body/ fragments for NWS forecast parsing
- unit/ measurement words
- Advanced radar + webcam intros
- Alarm/snooze templates
- Missing conditions + cities

Usage:
  python3 generate_v4.py                    # Generate all WAV files via Piper
  python3 generate_v4.py --manifest-only    # Print manifest without generating
  python3 generate_v4.py --new-only         # Only generate clips not in v3
  python3 generate_v4.py --dry-run          # Show what would be generated
"""
import json
import re
import subprocess
import sys
from pathlib import Path

PIPER = os.environ.get("PIPER_BIN", shutil.which("piper") or "piper")
PIPER_MODEL = "/tmp/piper_models/hfc_male.onnx"
RAW_DIR = Path("raw")

# ── Number to words engine (0-999) ──────────────────────────────────────

ONES = ["zero","one","two","three","four","five","six","seven","eight","nine",
        "ten","eleven","twelve","thirteen","fourteen","fifteen","sixteen",
        "seventeen","eighteen","nineteen"]
TENS = ["","","twenty","thirty","forty","fifty","sixty","seventy","eighty","ninety"]
HUNDREDS = ["one hundred","two hundred","three hundred","four hundred",
            "five hundred","six hundred","seven hundred","eight hundred","nine hundred"]

def num_to_words(n):
    if n < 0:
        return f"minus {num_to_words(abs(n))}"
    if n < 20:
        return ONES[n]
    if n < 100:
        t, o = divmod(n, 10)
        return TENS[t] + (f" {ONES[o]}" if o else "")
    if n < 1000:
        h, r = divmod(n, 100)
        if r == 0:
            return HUNDREDS[h - 1]
        return f"{HUNDREDS[h - 1]} {num_to_words(r)}"
    return str(n)  # fallback


def build_manifest():
    clips = {}

    # ══════════════════════════════════════════════════════════════════════
    # TEMPLATES
    # ══════════════════════════════════════════════════════════════════════
    clips["template/booting_1"] = "Now booting the Weather Star 5000 system, an open source project presented by Falcon Technix"
    clips["template/booting_2"] = "Starting up the Weather Star 5000 system, an open source project by Falcon Technix"
    clips["template/booting_3"] = "Initializing the Weather Star 5000, an open source project presented by Falcon Technix"
    clips["template/on_the_8s_1"] = "Now it's time, for your Local on the eights."
    clips["template/on_the_8s_2"] = "And now, here is your Local on the eights."
    clips["template/alarm_1"] = "Attention, your alarm is going off"
    clips["template/alarm_2"] = "Good morning, your alarm is now active"
    clips["template/snooze"] = "Snoozed, for 5 minutes"

    # ══════════════════════════════════════════════════════════════════════
    # TRANSITIONS — fixed current_intro (NO "in your area")
    # ══════════════════════════════════════════════════════════════════════
    transition_variants = {
        "current_intro": [
            "Current conditions",
            "Right now, the current conditions",
            "Here are the current conditions",
        ],
        "forecast_today": [
            "Your local forecast for today",
            "Here is the forecast for today",
            "The local forecast now, for today",
            "And now, your daytime forecast",
        ],
        "forecast_tonight": [
            "Your local forecast for tonight",
            "Here is the forecast for tonight",
            "The local forecast now, for tonight",
            "And now, your overnight forecast",
        ],
        "forecast_intro": [
            "And now, your local forecast from the National Weather Service",
            "Here is your local forecast from the National Weather Service",
            "Your local forecast now, from the National Weather Service",
        ],
        "extended_intro": [
            "And now, here is your extended forecast for the days ahead",
            "Your extended forecast now, for the coming days",
            "Here is the extended outlook for the days ahead",
        ],
        "extended_cont": [
            "And continuing now with your extended forecast",
            "Continuing with your extended forecast for the week",
            "The extended forecast continues now",
        ],
        "radar_intro": [
            "And now, your local doppler radar",
            "Here is your local doppler radar",
            "Your local doppler radar now",
        ],
        "radar_for": [
            "And now, your local doppler radar for",
            "Here is your local doppler radar for",
            "Your local doppler radar now, for",
        ],
        "advanced_radar": [
            "And now, the advanced doppler radar",
            "Here is the advanced radar view",
            "Advanced doppler radar now, for your area",
        ],
        "webcam_intro": [
            "And now, a live weather camera",
            "Here is a live camera view",
            "Live weather camera now",
        ],
        "observations_intro": [
            "And now, the latest observations from stations in your area",
            "Here are the latest weather observations for your area",
            "The latest conditions now, from reporting stations nearby",
        ],
        "regional_intro": [
            "And now, regional observations across the area",
            "Here are the regional weather observations",
            "Regional conditions now, from across the area",
        ],
        "hourly_intro": [
            "And now, your hourly forecast for the next twenty four hours",
            "Here is your hourly weather forecast",
            "Your hour by hour forecast now",
        ],
        "hourly_graph": [
            "And now, the hourly temperature graph for your area",
            "Here is the hourly temperature trend",
            "The temperature outlook now, hour by hour",
        ],
        "almanac_intro": [
            "And now, the almanac for today, with sunrise and sunset information",
            "Here is the almanac for today, including sun and moon data",
            "The almanac now, for today's sunrise and sunset times",
        ],
        "travel_intro": [
            "And now, the travel forecast across the country",
            "Here is your travel weather forecast",
            "The travel conditions now, for cities across the nation",
        ],
        "hazard_intro": [
            "Attention, a weather alert has been issued for your area",
            "A weather advisory is now in effect for your area",
            "We have a weather alert now, for your area",
        ],
        "spc_intro": [
            "And now, the storm prediction center outlook for severe weather",
            "Here is the storm prediction center outlook",
            "The severe weather outlook now, from the storm prediction center",
        ],
        "aqi_intro": [
            "And now, the air quality conditions in your area",
            "Here is the air quality index for your area",
        ],
        "pollen_intro": [
            "And now, the pollen forecast for your area",
            "Here is the pollen and allergy forecast",
        ],
        "traffic_intro": [
            "And now, traffic conditions in your area",
            "Here are the current traffic conditions",
        ],
    }
    for base, variants in transition_variants.items():
        for i, text in enumerate(variants, 1):
            clips[f"transition/{base}_{i}"] = text

    # ══════════════════════════════════════════════════════════════════════
    # CONNECTORS
    # ══════════════════════════════════════════════════════════════════════
    connector_variants = {
        "with_avg_temp": ["with an average temperature of", "and the average temperature is"],
        "for_surrounding": ["for the surrounding area", "across the surrounding region"],
        "sunrise_at": ["with sunrise this morning at", "sunrise is expected at"],
        "sunset_at": ["and sunset this evening at", "with sunset coming at"],
    }
    for base, variants in connector_variants.items():
        for i, text in enumerate(variants, 1):
            clips[f"connector/{base}_{i}"] = text

    clips["connector/stations_reporting"] = "stations reporting in the area"
    clips["connector/including"] = "including reports from"
    clips["connector/for_area"] = "for your area"
    clips["connector/aqi_value"] = "with an index value of"

    # ══════════════════════════════════════════════════════════════════════
    # TEMPERATURES: "X degrees"
    # ══════════════════════════════════════════════════════════════════════
    for n in range(-40, 141):
        clips[f"temp/{n}"] = f"{num_to_words(n)} degrees"

    for n in range(0, 141):
        clips[f"high/{n}"] = f"with a high of {num_to_words(n)}"

    for n in range(-40, 101):
        clips[f"low/{n}"] = f"and a low of {num_to_words(n)}"

    # ══════════════════════════════════════════════════════════════════════
    # NUMBERS 0-999 (standalone, no "degrees")
    # ══════════════════════════════════════════════════════════════════════
    for n in range(0, 1000):
        clips[f"number/{n}"] = num_to_words(n)

    # ══════════════════════════════════════════════════════════════════════
    # LETTERS A-Z (for Amber Alert license plates)
    # ══════════════════════════════════════════════════════════════════════
    for c in "ABCDEFGHIJKLMNOPQRSTUVWXYZ":
        clips[f"letter/{c.lower()}"] = c

    # ══════════════════════════════════════════════════════════════════════
    # DIGITS 0-9 (spoken clearly as individual digits)
    # ══════════════════════════════════════════════════════════════════════
    digit_words = ["zero","one","two","three","four","five","six","seven","eight","nine"]
    for i, word in enumerate(digit_words):
        clips[f"digit/{i}"] = word

    # ══════════════════════════════════════════════════════════════════════
    # CONDITIONS (expanded — all NOAA weather conditions)
    # ══════════════════════════════════════════════════════════════════════
    conditions = [
        ("clear", "under clear skies"),
        ("mostly_clear", "under mostly clear skies"),
        ("partly_cloudy", "under partly cloudy skies"),
        ("mostly_cloudy", "under mostly cloudy skies"),
        ("cloudy", "under cloudy skies"),
        ("overcast", "under overcast skies"),
        ("fair", "under fair skies"),
        ("sunny", "under sunny skies"),
        ("mostly_sunny", "under mostly sunny skies"),
        ("fog", "with fog in the area"),
        ("haze", "with haze across the area"),
        ("smoke", "with smoky conditions"),
        ("light_rain", "with light rain falling"),
        ("rain", "with rain falling across the area"),
        ("heavy_rain", "with heavy rain"),
        ("isolated_rain", "with isolated rain showers"),
        ("scattered_showers", "with scattered showers"),
        ("showers", "with showers in the area"),
        ("drizzle", "with drizzle in the area"),
        ("freezing_drizzle", "with freezing drizzle"),
        ("light_snow", "with light snow falling"),
        ("snow", "with snow falling"),
        ("heavy_snow", "with heavy snow"),
        ("flurries", "with snow flurries"),
        ("blowing_snow", "with blowing snow"),
        ("ice_pellets", "with ice pellets"),
        ("sleet", "with sleet"),
        ("freezing_rain", "with freezing rain"),
        ("ice_storm", "with an ice storm"),
        ("wintry_mix", "with a wintry mix"),
        ("scattered_thunderstorms", "with scattered thunderstorms"),
        ("thunderstorms", "with thunderstorms"),
        ("showers_tstorms", "with showers and thunderstorms"),
        ("isolated_thunderstorms", "with isolated thunderstorms"),
        ("scattered_rain", "with scattered rain"),
        ("windy", "and windy conditions"),
        ("breezy", "with breezy conditions"),
        ("dust", "with blowing dust"),
        ("hot", "with hot conditions"),
        ("cold", "with cold conditions"),
        ("tornado", "with tornado activity reported"),
        ("tropical_storm", "with tropical storm conditions"),
        ("hurricane", "with hurricane conditions"),
    ]
    for key, phrase in conditions:
        clips[f"condition/{key}"] = phrase

    # ══════════════════════════════════════════════════════════════════════
    # HAZARD TYPES (NWS alert products)
    # ══════════════════════════════════════════════════════════════════════
    hazards = [
        ("tornado_warning", "tornado warning"),
        ("tornado_watch", "tornado watch"),
        ("severe_thunderstorm_warning", "severe thunderstorm warning"),
        ("severe_thunderstorm_watch", "severe thunderstorm watch"),
        ("flash_flood_warning", "flash flood warning"),
        ("flash_flood_watch", "flash flood watch"),
        ("flood_warning", "flood warning"),
        ("flood_watch", "flood watch"),
        ("winter_storm_warning", "winter storm warning"),
        ("winter_storm_watch", "winter storm watch"),
        ("winter_weather_advisory", "winter weather advisory"),
        ("wind_advisory", "wind advisory"),
        ("high_wind_warning", "high wind warning"),
        ("heat_advisory", "heat advisory"),
        ("excessive_heat_warning", "excessive heat warning"),
        ("freeze_warning", "freeze warning"),
        ("frost_advisory", "frost advisory"),
        ("dense_fog_advisory", "dense fog advisory"),
        ("fire_weather_watch", "fire weather watch"),
        ("red_flag_warning", "red flag warning"),
        ("dust_storm_warning", "dust storm warning"),
        ("blizzard_warning", "blizzard warning"),
        ("ice_storm_warning", "ice storm warning"),
        ("hurricane_warning", "hurricane warning"),
        ("tropical_storm_warning", "tropical storm warning"),
        ("storm_surge_warning", "storm surge warning"),
        ("tsunami_warning", "tsunami warning"),
        ("extreme_wind_warning", "extreme wind warning"),
        ("special_weather_statement", "special weather statement"),
    ]
    for key, phrase in hazards:
        clips[f"hazard/{key}"] = phrase

    # ══════════════════════════════════════════════════════════════════════
    # EAS ACTION PHRASES
    # ══════════════════════════════════════════════════════════════════════
    eas_phrases = [
        ("take_cover", "take cover immediately"),
        ("shelter_in_place", "shelter in place"),
        ("evacuate", "evacuate the area immediately"),
        ("all_clear", "the all clear has been given"),
        ("this_is_a_test", "this is a test of the emergency alert system"),
        ("not_a_test", "this is not a test"),
        ("amber_alert", "an amber alert has been issued"),
        ("silver_alert", "a silver alert has been issued"),
        ("blue_alert", "a blue alert has been issued"),
    ]
    for key, phrase in eas_phrases:
        clips[f"eas/{key}"] = phrase

    # ══════════════════════════════════════════════════════════════════════
    # AQI CATEGORIES
    # ══════════════════════════════════════════════════════════════════════
    aqi_cats = [
        ("good", "the air quality is good"),
        ("moderate", "the air quality is moderate"),
        ("unhealthy_sensitive", "the air quality is unhealthy for sensitive groups"),
        ("unhealthy", "the air quality is unhealthy"),
        ("very_unhealthy", "the air quality is very unhealthy"),
        ("hazardous", "the air quality is hazardous"),
    ]
    for key, phrase in aqi_cats:
        clips[f"aqi/{key}"] = phrase

    # ══════════════════════════════════════════════════════════════════════
    # POLLEN TYPES + LEVELS
    # ══════════════════════════════════════════════════════════════════════
    for ptype in ["tree", "grass", "weed", "mold", "ragweed"]:
        clips[f"pollen/{ptype}"] = f"{ptype} pollen"

    for level in ["low", "moderate", "high", "very_high"]:
        label = level.replace("_", " ")
        clips[f"pollen/is_{level}"] = f"is {label}"

    # ══════════════════════════════════════════════════════════════════════
    # FORECAST BODY FRAGMENTS (for NWS forecast parsing)
    # ══════════════════════════════════════════════════════════════════════
    forecast_frags = [
        ("highs_near", "with highs near"),
        ("lows_near", "with lows near"),
        ("winds_from", "winds from the"),
        ("chance_of_rain", "chance of rain"),
        ("chance_of_snow", "chance of snow"),
        ("chance_of_thunderstorms", "chance of thunderstorms"),
        ("chance_of_showers", "chance of showers"),
        ("clearing_late", "clearing late"),
        ("overnight", "overnight"),
        ("becoming", "becoming"),
        ("diminishing", "diminishing by evening"),
        ("increasing_clouds", "with increasing clouds"),
        ("decreasing_clouds", "with decreasing clouds"),
        ("areas_of_fog", "areas of fog early"),
        ("patchy_frost", "with patchy frost"),
        ("wind_chill", "wind chill values"),
        ("heat_index", "heat index values"),
    ]
    for key, phrase in forecast_frags:
        clips[f"forecast_body/{key}"] = phrase

    # ══════════════════════════════════════════════════════════════════════
    # UNITS
    # ══════════════════════════════════════════════════════════════════════
    units = [
        ("percent", "percent"),
        ("inches", "inches"),
        ("feet", "feet"),
        ("miles", "miles"),
        ("miles_per_hour", "miles per hour"),
        ("millibars", "millibars"),
        ("knots", "knots"),
        ("degrees", "degrees"),
    ]
    for key, phrase in units:
        clips[f"unit/{key}"] = phrase

    # ══════════════════════════════════════════════════════════════════════
    # DAYS (with variants for natural variety)
    # ══════════════════════════════════════════════════════════════════════
    for day in ["Monday","Tuesday","Wednesday","Thursday","Friday","Saturday","Sunday"]:
        clips[f"day/{day.lower()}_1"] = f"For {day}, you can expect"
        clips[f"day/{day.lower()}_2"] = f"On {day}"
        clips[f"day/{day.lower()}_3"] = f"{day}"
    clips["day/today_1"] = "For today, you can expect"
    clips["day/today_2"] = "Today"
    clips["day/tonight_1"] = "For tonight, you can expect"
    clips["day/tonight_2"] = "Tonight"
    clips["day/tomorrow_1"] = "For tomorrow, you can expect"
    clips["day/tomorrow_2"] = "Tomorrow"
    clips["day/this_afternoon"] = "This afternoon"

    # ══════════════════════════════════════════════════════════════════════
    # TIME
    # ══════════════════════════════════════════════════════════════════════
    for h in range(1, 13):
        for p in ["AM", "PM"]:
            clips[f"time/{h}_{p.lower()}"] = f"at {h} {p}"
    clips["time/noon"] = "at noon"
    clips["time/midnight"] = "at midnight"

    # ══════════════════════════════════════════════════════════════════════
    # CITIES (expanded — top 100 US + NM local + key weather cities)
    # ══════════════════════════════════════════════════════════════════════
    all_cities = [
        # ── AL — Alabama ────────────────────────────────────────────────
        "Birmingham", "Montgomery", "Huntsville", "Mobile", "Tuscaloosa",
        "Hoover", "Dothan", "Auburn", "Decatur", "Madison",
        "Florence", "Gadsden", "Vestavia Hills", "Prattville", "Phenix City",
        "Alabaster", "Bessemer", "Enterprise", "Opelika", "Homewood",
        "Northport", "Anniston", "Prichard", "Athens", "Daphne",
        "Pelham", "Oxford", "Albertville", "Selma", "Troy",
        "Helena", "Mountain Brook", "Trussville", "Center Point", "Fairhope",
        "Ozark", "Alexander City", "Cullman", "Jasper", "Talladega",
        "Scottsboro", "Muscle Shoals", "Fort Payne", "Hartselle", "Hueytown",
        "Millbrook", "Gardendale", "Saraland", "Foley", "Gulf Shores",
        # ── AK — Alaska ─────────────────────────────────────────────────
        "Anchorage", "Fairbanks", "Juneau", "Sitka", "Ketchikan",
        "Wasilla", "Kenai", "Kodiak", "Bethel", "Palmer",
        "Homer", "Soldotna", "Valdez", "Nome", "Barrow",
        "Seward", "Cordova", "Kotzebue", "Dillingham", "Wrangell",
        # ── AZ — Arizona ────────────────────────────────────────────────
        "Phoenix", "Tucson", "Mesa", "Chandler", "Scottsdale",
        "Glendale", "Gilbert", "Tempe", "Peoria", "Surprise",
        "Yuma", "Avondale", "Goodyear", "Flagstaff", "Buckeye",
        "Lake Havasu City", "Casa Grande", "Maricopa", "Sierra Vista", "Prescott",
        "Bullhead City", "Prescott Valley", "Apache Junction", "Marana", "Queen Creek",
        "El Mirage", "Kingman", "San Tan Valley", "Oro Valley", "Florence",
        "Fountain Hills", "Nogales", "Douglas", "Eloy", "Payson",
        "Sahuarita", "Sedona", "Springerville", "Globe", "Coolidge",
        "Cottonwood", "Show Low", "Winslow", "Page", "Safford",
        "Somerton", "Anthem", "Sun City", "Sun City West", "Green Valley",
        # ── AR — Arkansas ───────────────────────────────────────────────
        "Little Rock", "Fort Smith", "Fayetteville", "Springdale", "Jonesboro",
        "North Little Rock", "Conway", "Rogers", "Pine Bluff", "Bentonville",
        "Hot Springs", "Benton", "Texarkana", "Sherwood", "Jacksonville",
        "Cabot", "Paragould", "Russellville", "Bella Vista", "West Memphis",
        "Van Buren", "El Dorado", "Maumelle", "Bryant", "Siloam Springs",
        "Searcy", "Harrison", "Blytheville", "Forrest City", "Mountain Home",
        "Marion", "Helena", "Camden", "Batesville", "Arkadelphia",
        "Magnolia", "Malvern", "Stuttgart", "Clarksville", "Monticello",
        # ── CA — California ──────────────────────────────────────────────
        "Los Angeles", "San Diego", "San Jose", "San Francisco", "Fresno",
        "Sacramento", "Long Beach", "Oakland", "Bakersfield", "Anaheim",
        "Santa Ana", "Riverside", "Stockton", "Irvine", "Chula Vista",
        "Fremont", "San Bernardino", "Modesto", "Moreno Valley", "Fontana",
        "Glendale", "Huntington Beach", "Santa Clarita", "Garden Grove", "Oceanside",
        "Rancho Cucamonga", "Ontario", "Santa Rosa", "Elk Grove", "Corona",
        "Lancaster", "Palmdale", "Salinas", "Pomona", "Hayward",
        "Escondido", "Sunnyvale", "Torrance", "Pasadena", "Orange",
        "Roseville", "Fullerton", "Visalia", "Thousand Oaks", "Concord",
        "Simi Valley", "Santa Maria", "Santa Barbara", "Victorville", "Vallejo",
        "Berkeley", "El Monte", "Downey", "Costa Mesa", "Inglewood",
        "Carlsbad", "Fairfield", "Murrieta", "Temecula", "West Covina",
        "Norwalk", "El Cajon", "Burbank", "Antioch", "Daly City",
        "Redding", "Merced", "Chico", "Napa", "Santa Cruz",
        "San Luis Obispo", "Eureka", "Palm Springs", "Clovis", "Hanford",
        "Lodi", "Madera", "Turlock", "Tulare", "Yuba City",
        "San Rafael", "Palo Alto", "Mountain View", "Redwood City", "Manteca",
        "Tracy", "Pleasanton", "Livermore", "Vacaville", "Davis",
        "Woodland", "San Clemente", "Camarillo", "Lompoc", "Gilroy",
        "Porterville", "Hollister", "Banning", "Hemet", "Lake Elsinore",
        # ── CO — Colorado ───────────────────────────────────────────────
        "Denver", "Colorado Springs", "Aurora", "Fort Collins", "Lakewood",
        "Thornton", "Arvada", "Westminster", "Pueblo", "Centennial",
        "Boulder", "Greeley", "Longmont", "Loveland", "Grand Junction",
        "Broomfield", "Castle Rock", "Commerce City", "Parker", "Littleton",
        "Northglenn", "Brighton", "Englewood", "Wheat Ridge", "Durango",
        "Steamboat Springs", "Montrose", "Canon City", "Sterling", "Trinidad",
        "Cortez", "Glenwood Springs", "Alamosa", "Craig", "Delta",
        "Lamar", "Salida", "Rifle", "Fruita", "Vail",
        "Aspen", "Estes Park", "Breckenridge", "Telluride", "San Luis Valley",
        # ── CT — Connecticut ─────────────────────────────────────────────
        "Bridgeport", "New Haven", "Hartford", "Stamford", "Waterbury",
        "Norwalk", "Danbury", "New Britain", "Bristol", "Meriden",
        "Milford", "West Haven", "Middletown", "Norwich", "Shelton",
        "Torrington", "New London", "Ansonia", "Derby", "Groton",
        "Windham", "Naugatuck", "Glastonbury", "Farmington", "Manchester",
        "Enfield", "Vernon", "Newington", "Wethersfield", "East Hartford",
        "West Hartford", "Hamden", "Trumbull", "Guilford", "Southington",
        "Cheshire", "Wallingford", "Simsbury", "Avon", "Branford",
        # ── DE — Delaware ───────────────────────────────────────────────
        "Wilmington", "Dover", "Newark", "Middletown", "Bear",
        "Glasgow", "Brookside", "Hockessin", "Smyrna", "Milford",
        "Seaford", "Georgetown", "Elsmere", "New Castle", "Millsboro",
        "Laurel", "Lewes", "Rehoboth Beach", "Harrington", "Camden",
        # ── FL — Florida ─────────────────────────────────────────────────
        "Jacksonville", "Miami", "Tampa", "Orlando", "St. Petersburg",
        "Hialeah", "Port St. Lucie", "Cape Coral", "Tallahassee", "Fort Lauderdale",
        "Pembroke Pines", "Hollywood", "Miramar", "Gainesville", "Coral Springs",
        "Clearwater", "Palm Bay", "Lakeland", "Pompano Beach", "West Palm Beach",
        "Davie", "Miami Gardens", "Sunrise", "Boca Raton", "Deltona",
        "Plantation", "Largo", "Deerfield Beach", "Palm Coast", "Melbourne",
        "Boynton Beach", "Lauderhill", "Fort Myers", "Kissimmee", "Ocala",
        "Daytona Beach", "Homestead", "Tamarac", "Delray Beach", "Sanford",
        "Sarasota", "Bradenton", "Bonita Springs", "Key West", "Naples",
        "Panama City", "Pensacola", "Winter Haven", "Dunedin", "Titusville",
        "Crestview", "Vero Beach", "Destin", "St. Augustine", "Apopka",
        "Clermont", "Oviedo", "Winter Garden", "Winter Park", "Leesburg",
        "Sebring", "Palatka", "Fernandina Beach", "Marco Island", "Punta Gorda",
        # ── GA — Georgia ─────────────────────────────────────────────────
        "Atlanta", "Columbus", "Augusta", "Savannah", "Athens",
        "Sandy Springs", "Roswell", "Johns Creek", "Albany", "Warner Robins",
        "Alpharetta", "Marietta", "Valdosta", "Smyrna", "Dunwoody",
        "Macon", "Brookhaven", "Peachtree City", "Stonecrest", "Newnan",
        "Dalton", "Gainesville", "Milton", "Hinesville", "Statesboro",
        "Kennesaw", "Lawrenceville", "Duluth", "Woodstock", "Stockbridge",
        "Carrollton", "Canton", "McDonough", "Acworth", "Griffin",
        "Pooler", "Evans", "LaGrange", "Rome", "Martinez",
        "Douglasville", "Peachtree Corners", "Sugar Hill", "Snellville", "Tifton",
        "Thomasville", "Waycross", "Brunswick", "Cartersville", "Milledgeville",
        # ── HI — Hawaii ──────────────────────────────────────────────────
        "Honolulu", "Pearl City", "Hilo", "Kailua", "Waipahu",
        "Kaneohe", "Mililani Town", "Kahului", "Ewa Beach", "Kapolei",
        "Kihei", "Lahaina", "Wailuku", "Aiea", "Wahiawa",
        "Lihue", "Kapaa", "Waimea", "Kona", "Laie",
        # ── ID — Idaho ───────────────────────────────────────────────────
        "Boise", "Meridian", "Nampa", "Idaho Falls", "Caldwell",
        "Pocatello", "Coeur d'Alene", "Twin Falls", "Lewiston", "Post Falls",
        "Rexburg", "Eagle", "Moscow", "Kuna", "Mountain Home",
        "Ammon", "Chubbuck", "Hayden", "Blackfoot", "Garden City",
        "Jerome", "Burley", "Star", "Sandpoint", "Rupert",
        "Emmett", "Hailey", "Payette", "Weiser", "Rathdrum",
        # ── IL — Illinois ────────────────────────────────────────────────
        "Chicago", "Aurora", "Naperville", "Joliet", "Rockford",
        "Springfield", "Elgin", "Peoria", "Champaign", "Waukegan",
        "Cicero", "Bloomington", "Arlington Heights", "Evanston", "Decatur",
        "Schaumburg", "Bolingbrook", "Palatine", "Skokie", "Des Plaines",
        "Orland Park", "Tinley Park", "Oak Lawn", "Berwyn", "Normal",
        "Mount Prospect", "Wheaton", "Hoffman Estates", "Oak Park", "Downers Grove",
        "Elmhurst", "Glenview", "DeKalb", "Lombard", "Moline",
        "Buffalo Grove", "Bartlett", "Urbana", "Quincy", "Crystal Lake",
        "Plainfield", "Streamwood", "Carol Stream", "Romeoville", "Rock Island",
        "Hanover Park", "Carpentersville", "Wheeling", "Park Ridge", "Addison",
        "Calumet City", "Danville", "St. Charles", "Lake in the Hills", "Algonquin",
        "Belleville", "Granite City", "Edwardsville", "East St. Louis", "Carbondale",
        "Galesburg", "Kankakee", "Freeport", "Effingham", "Marion",
        "Mattoon", "Jacksonville", "Ottawa", "Sterling", "Dixon",
        # ── IN — Indiana ─────────────────────────────────────────────────
        "Indianapolis", "Fort Wayne", "Evansville", "South Bend", "Carmel",
        "Fishers", "Bloomington", "Hammond", "Gary", "Lafayette",
        "Muncie", "Terre Haute", "Kokomo", "Noblesville", "Anderson",
        "Greenwood", "Elkhart", "Mishawaka", "Lawrence", "Jeffersonville",
        "Columbus", "New Albany", "Portage", "Westfield", "Valparaiso",
        "Goshen", "Michigan City", "West Lafayette", "Richmond", "Marion",
        "Crown Point", "Plainfield", "Franklin", "La Porte", "Vincennes",
        "Shelbyville", "Logansport", "New Castle", "Seymour", "Connersville",
        "Bedford", "Martinsville", "Greenfield", "Crawfordsville", "Warsaw",
        "Jasper", "Huntington", "Lebanon", "Hobart", "East Chicago",
        # ── IA — Iowa ────────────────────────────────────────────────────
        "Des Moines", "Cedar Rapids", "Davenport", "Sioux City", "Iowa City",
        "Waterloo", "Council Bluffs", "Ames", "Dubuque", "West Des Moines",
        "Ankeny", "Urbandale", "Cedar Falls", "Marion", "Bettendorf",
        "Mason City", "Marshalltown", "Clinton", "Burlington", "Fort Dodge",
        "Ottumwa", "Muscatine", "Coralville", "Johnston", "North Liberty",
        "Newton", "Indianola", "Waukee", "Grinnell", "Oskaloosa",
        "Spencer", "Fort Madison", "Keokuk", "Boone", "Pella",
        "Clive", "Norwalk", "Altoona", "Waverly", "Storm Lake",
        # ── KS — Kansas ──────────────────────────────────────────────────
        "Wichita", "Overland Park", "Kansas City", "Olathe", "Topeka",
        "Lawrence", "Shawnee", "Manhattan", "Lenexa", "Salina",
        "Hutchinson", "Leavenworth", "Leawood", "Dodge City", "Garden City",
        "Emporia", "Derby", "Junction City", "Prairie Village", "Liberal",
        "Hays", "Pittsburg", "Newton", "Great Bend", "McPherson",
        "El Dorado", "Ottawa", "Arkansas City", "Winfield", "Atchison",
        "Parsons", "Coffeyville", "Independence", "Chanute", "Wellington",
        # ── KY — Kentucky ───────────────────────────────────────────────
        "Louisville", "Lexington", "Bowling Green", "Owensboro", "Covington",
        "Richmond", "Georgetown", "Florence", "Hopkinsville", "Nicholasville",
        "Elizabethtown", "Henderson", "Frankfort", "Paducah", "Ashland",
        "Radcliff", "Murray", "Danville", "Madisonville", "Somerset",
        "Erlanger", "Bardstown", "Winchester", "Shelbyville", "Campbellsville",
        "Morehead", "Berea", "London", "Corbin", "Middlesboro",
        "Pikeville", "Hazard", "Glasgow", "Mount Sterling", "Harrodsburg",
        # ── LA — Louisiana ───────────────────────────────────────────────
        "New Orleans", "Baton Rouge", "Shreveport", "Metairie", "Lafayette",
        "Lake Charles", "Kenner", "Bossier City", "Monroe", "Alexandria",
        "Houma", "New Iberia", "Laplace", "Slidell", "Central",
        "Ruston", "Sulphur", "Hammond", "Natchitoches", "Gonzales",
        "Pineville", "Thibodaux", "Opelousas", "Minden", "Crowley",
        "Morgan City", "Abbeville", "Bogalusa", "Bastrop", "Eunice",
        "Jennings", "DeRidder", "Breaux Bridge", "Rayne", "Ville Platte",
        # ── ME — Maine ───────────────────────────────────────────────────
        "Portland", "Lewiston", "Bangor", "South Portland", "Auburn",
        "Biddeford", "Sanford", "Augusta", "Saco", "Scarborough",
        "Brunswick", "Westbrook", "Windham", "Gorham", "Waterville",
        "Kennebunk", "Presque Isle", "Caribou", "Ellsworth", "Rockland",
        "Bath", "Brewer", "Belfast", "Calais", "Bar Harbor",
        # ── MD — Maryland ───────────────────────────────────────────────
        "Baltimore", "Frederick", "Rockville", "Gaithersburg", "Bowie",
        "Hagerstown", "Annapolis", "College Park", "Salisbury", "Laurel",
        "Greenbelt", "Cumberland", "Hyattsville", "Takoma Park", "Westminster",
        "Cambridge", "Easton", "Elkton", "Aberdeen", "Havre de Grace",
        "Bel Air", "Towson", "Columbia", "Ellicott City", "Glen Burnie",
        "Waldorf", "Severna Park", "Catonsville", "Dundalk", "Essex",
        "Germantown", "Silver Spring", "Bethesda", "Wheaton", "Potomac",
        "Owings Mills", "Pikesville", "Pasadena", "Odenton", "Crofton",
        # ── MA — Massachusetts ───────────────────────────────────────────
        "Boston", "Worcester", "Springfield", "Cambridge", "Lowell",
        "Brockton", "New Bedford", "Quincy", "Lynn", "Fall River",
        "Newton", "Lawrence", "Somerville", "Framingham", "Haverhill",
        "Waltham", "Malden", "Brookline", "Plymouth", "Medford",
        "Taunton", "Chicopee", "Weymouth", "Revere", "Peabody",
        "Methuen", "Barnstable", "Pittsfield", "Attleboro", "Leominster",
        "Salem", "Westfield", "Beverly", "Fitchburg", "Holyoke",
        "Chelsea", "Everett", "Northampton", "Marlborough", "Amherst",
        "Gloucester", "Natick", "Needham", "Wellesley", "Hyannis",
        "Falmouth", "Nantucket", "Oak Bluffs", "Provincetown", "Wareham",
        # ── MI — Michigan ────────────────────────────────────────────────
        "Detroit", "Grand Rapids", "Warren", "Sterling Heights", "Ann Arbor",
        "Lansing", "Flint", "Dearborn", "Livonia", "Troy",
        "Westland", "Farmington Hills", "Kalamazoo", "Wyoming", "Southfield",
        "Rochester Hills", "Taylor", "Pontiac", "St. Clair Shores", "Royal Oak",
        "Novi", "Dearborn Heights", "Battle Creek", "Saginaw", "Kentwood",
        "East Lansing", "Roseville", "Portage", "Midland", "Lincoln Park",
        "Muskegon", "Holland", "Bay City", "Jackson", "Mount Pleasant",
        "Traverse City", "Marquette", "Alpena", "Petoskey", "Cadillac",
        "Big Rapids", "Escanaba", "Iron Mountain", "Sault Ste. Marie", "Ludington",
        "Manistee", "Gaylord", "Houghton", "Cheboygan", "Mackinaw City",
        # ── MN — Minnesota ──────────────────────────────────────────────
        "Minneapolis", "St. Paul", "Rochester", "Duluth", "Bloomington",
        "Brooklyn Park", "Plymouth", "Maple Grove", "Woodbury", "St. Cloud",
        "Eagan", "Eden Prairie", "Coon Rapids", "Burnsville", "Blaine",
        "Lakeville", "Minnetonka", "Apple Valley", "Edina", "Mankato",
        "St. Louis Park", "Moorhead", "Shakopee", "Maplewood", "Cottage Grove",
        "Richfield", "Rosemount", "Inver Grove Heights", "Andover", "Savage",
        "Fridley", "Ramsey", "Oakdale", "Winona", "Chanhassen",
        "Prior Lake", "Willmar", "Hastings", "Faribault", "Owatonna",
        "Austin", "Albert Lea", "Fergus Falls", "Brainerd", "Bemidji",
        "Hibbing", "Virginia", "Marshall", "Worthington", "New Ulm",
        # ── MS — Mississippi ─────────────────────────────────────────────
        "Jackson", "Gulfport", "Southaven", "Hattiesburg", "Biloxi",
        "Meridian", "Tupelo", "Olive Branch", "Greenville", "Horn Lake",
        "Clinton", "Pearl", "Madison", "Starkville", "Ridgeland",
        "Columbus", "Vicksburg", "Pascagoula", "Brandon", "Oxford",
        "Laurel", "Ocean Springs", "Hernando", "Natchez", "Clarksdale",
        "Corinth", "Moss Point", "Grenada", "Brookhaven", "Long Beach",
        "Picayune", "McComb", "Bay St. Louis", "Gautier", "D'Iberville",
        "Cleveland", "West Point", "Indianola", "Yazoo City", "Canton",
        # ── MO — Missouri ───────────────────────────────────────────────
        "Kansas City", "St. Louis", "Springfield", "Columbia", "Independence",
        "Lee's Summit", "O'Fallon", "St. Joseph", "St. Charles", "St. Peters",
        "Blue Springs", "Florissant", "Joplin", "Chesterfield", "Jefferson City",
        "Cape Girardeau", "Wildwood", "University City", "Ballwin", "Raytown",
        "Liberty", "Wentzville", "Webster Groves", "Gladstone", "Sedalia",
        "Hannibal", "Kirksville", "Warrensburg", "Rolla", "Poplar Bluff",
        "West Plains", "Sikeston", "Kennett", "Moberly", "Marshall",
        "Mexico", "Nevada", "Excelsior Springs", "Branson", "Lebanon",
        # ── MT — Montana ────────────────────────────────────────────────
        "Billings", "Missoula", "Great Falls", "Bozeman", "Butte",
        "Helena", "Kalispell", "Havre", "Anaconda", "Miles City",
        "Belgrade", "Livingston", "Laurel", "Whitefish", "Lewistown",
        "Sidney", "Glendive", "Glasgow", "Hamilton", "Polson",
        "Dillon", "Cut Bank", "Wolf Point", "Libby", "Deer Lodge",
        # ── NE — Nebraska ───────────────────────────────────────────────
        "Omaha", "Lincoln", "Bellevue", "Grand Island", "Kearney",
        "Fremont", "Hastings", "Norfolk", "North Platte", "Columbus",
        "Papillion", "La Vista", "Scottsbluff", "South Sioux City", "Beatrice",
        "Lexington", "Alliance", "Gering", "Blair", "York",
        "McCook", "Nebraska City", "Seward", "Chadron", "Sidney",
        "Wayne", "Holdrege", "Ogallala", "Broken Bow", "Wahoo",
        # ── NV — Nevada ──────────────────────────────────────────────────
        "Las Vegas", "Henderson", "Reno", "North Las Vegas", "Sparks",
        "Carson City", "Fernley", "Elko", "Mesquite", "Boulder City",
        "Fallon", "Winnemucca", "West Wendover", "Ely", "Pahrump",
        "Dayton", "Spring Creek", "Incline Village", "Laughlin", "Gardnerville",
        # ── NH — New Hampshire ───────────────────────────────────────────
        "Manchester", "Nashua", "Concord", "Derry", "Dover",
        "Rochester", "Salem", "Merrimack", "Hudson", "Londonderry",
        "Keene", "Bedford", "Portsmouth", "Goffstown", "Laconia",
        "Hampton", "Milford", "Exeter", "Windham", "Hooksett",
        "Claremont", "Lebanon", "Somersworth", "Hanover", "Amherst",
        "Raymond", "Conway", "Berlin", "Newmarket", "Durham",
        # ── NJ — New Jersey ──────────────────────────────────────────────
        "Newark", "Jersey City", "Paterson", "Elizabeth", "Lakewood",
        "Edison", "Woodbridge", "Toms River", "Hamilton", "Trenton",
        "Clifton", "Camden", "Brick", "Cherry Hill", "Passaic",
        "Union City", "Old Bridge", "Middletown", "Bayonne", "East Orange",
        "Franklin", "North Bergen", "Vineland", "Piscataway", "New Brunswick",
        "Hoboken", "Perth Amboy", "West New York", "Plainfield", "Hackensack",
        "Sayreville", "Kearny", "Linden", "Atlantic City", "Morristown",
        "Montclair", "Somerville", "Princeton", "Asbury Park", "Cape May",
        "Freehold", "Red Bank", "Maplewood", "Westfield", "Cranford",
        # ── NM — New Mexico ──────────────────────────────────────────────
        "Albuquerque", "Las Cruces", "Rio Rancho", "Santa Fe", "Roswell",
        "Farmington", "Clovis", "Hobbs", "Carlsbad", "Gallup",
        # NM — all cities/towns/pueblos/CDPs with 1,000+ population
        "Agua Fria", "Alamogordo", "Algodones", "Angel Fire", "Anthony",
        "Artesia", "Aztec", "Bayard", "Belen", "Bernalillo",
        "Bloomfield", "Bosque Farms", "Capitan", "Chaparral",
        "Chimayo", "Church Rock", "Clayton", "Corrales",
        "Crownpoint", "Deming", "Dexter", "Dulce", "Edgewood",
        "El Cerro", "El Paso", "El Rancho", "Eldorado at Santa Fe", "Elephant Butte",
        "Espanola", "Estancia", "Eunice", "Flora Vista",
        "Grants", "Hatch", "Hurley",
        "Isleta", "Jal", "Jarales", "Jemez Pueblo",
        "La Cienega", "La Huerta", "La Luz", "La Mesilla", "La Union",
        "Lordsburg", "Los Alamos", "Los Chaves",
        "Los Lunas", "Los Ranchos de Albuquerque", "Lovington",
        "Mesilla", "Milan", "Moriarty", "Mountainair",
        "Nambe", "North Valley",
        "Ohkay Owingeh", "Peralta", "Placitas", "Pojoaque", "Portales",
        "Questa", "Radium Springs", "Ranchos de Taos", "Raton",
        "Rio Communities", "Ruidoso", "Ruidoso Downs",
        "San Felipe Pueblo", "San Ysidro", "Sandia Heights",
        "Santa Clara", "Santa Rosa", "Santa Teresa",
        "Santo Domingo Pueblo", "Shiprock", "Silver City", "Socorro",
        "South Valley", "Sunland Park",
        "Taos", "Taos Pueblo", "Tesuque", "Thoreau",
        "Tome", "Truth or Consequences", "Tucumcari", "Tularosa",
        "Upper Fruitland", "Vado", "Valencia", "Waterflow",
        "White Rock", "White Sands", "Zuni Pueblo",
        # Nearby CO/TX towns that appear on NM weather
        "San Luis Valley", "Cortez",
        # ── NY — New York ────────────────────────────────────────────────
        "New York", "Buffalo", "Rochester", "Yonkers", "Syracuse",
        "Albany", "New Rochelle", "Mount Vernon", "Schenectady", "Utica",
        "White Plains", "Hempstead", "Troy", "Niagara Falls", "Binghamton",
        "Freeport", "Long Beach", "Valley Stream", "Rome", "North Tonawanda",
        "Ithaca", "Jamestown", "Elmira", "Poughkeepsie", "Saratoga Springs",
        "Watertown", "Plattsburgh", "Glen Cove", "Kingston", "Oswego",
        "Oneonta", "Cortland", "Ogdensburg", "Glens Falls", "Batavia",
        "Amsterdam", "Canandaigua", "Oneida", "Corning", "Massena",
        "Lockport", "Dunkirk", "Hornell", "Beacon", "Peekskill",
        # ── NC — North Carolina ──────────────────────────────────────────
        "Charlotte", "Raleigh", "Greensboro", "Durham", "Winston-Salem",
        "Fayetteville", "Cary", "Wilmington", "High Point", "Concord",
        "Greenville", "Asheville", "Gastonia", "Jacksonville", "Chapel Hill",
        "Huntersville", "Apex", "Hickory", "Wake Forest", "Indian Trail",
        "Mooresville", "Holly Springs", "Kannapolis", "Burlington", "Monroe",
        "Sanford", "Salisbury", "New Bern", "Goldsboro", "Cornelius",
        "Lumberton", "Wilson", "Statesville", "Rocky Mount", "Fuquay-Varina",
        "Matthews", "Kernersville", "Mint Hill", "Morrisville", "Garner",
        "Hendersonville", "Kinston", "Shelby", "Boone", "Thomasville",
        "Asheboro", "Henderson", "Laurinburg", "Elizabeth City", "Morganton",
        "Lexington", "Albemarle", "Leland", "Brevard", "Pinehurst",
        "Southern Pines", "Outer Banks", "Kill Devil Hills", "Nags Head", "Manteo",
        # ── ND — North Dakota ────────────────────────────────────────────
        "Fargo", "Bismarck", "Grand Forks", "Minot", "West Fargo",
        "Williston", "Dickinson", "Mandan", "Jamestown", "Wahpeton",
        "Devils Lake", "Valley City", "Grafton", "Beulah", "Rugby",
        "Bottineau", "Lisbon", "Harvey", "Carrington", "Watford City",
        # ── OH — Ohio ────────────────────────────────────────────────────
        "Columbus", "Cleveland", "Cincinnati", "Toledo", "Akron",
        "Dayton", "Parma", "Canton", "Youngstown", "Lorain",
        "Hamilton", "Springfield", "Kettering", "Elyria", "Lakewood",
        "Cuyahoga Falls", "Euclid", "Mentor", "Dublin", "Beavercreek",
        "Mansfield", "Strongsville", "Fairfield", "Findlay", "Grove City",
        "Huber Heights", "Newark", "Westerville", "North Olmsted", "Reynoldsburg",
        "Lancaster", "Lima", "Delaware", "Stow", "Zanesville",
        "Wooster", "Westlake", "Chillicothe", "Medina", "Sandusky",
        "Tiffin", "Ashland", "Norwalk", "Ashtabula", "Bowling Green",
        "Marion", "Defiance", "Alliance", "Xenia", "Portsmouth",
        "Circleville", "Troy", "Piqua", "Sidney", "Marietta",
        # ── OK — Oklahoma ───────────────────────────────────────────────
        "Oklahoma City", "Tulsa", "Norman", "Broken Arrow", "Edmond",
        "Lawton", "Moore", "Midwest City", "Enid", "Stillwater",
        "Muskogee", "Bartlesville", "Owasso", "Shawnee", "Yukon",
        "Ardmore", "Ponca City", "Duncan", "Del City", "Bixby",
        "Sapulpa", "Mustang", "Sand Springs", "Altus", "Bethany",
        "Claremore", "El Reno", "McAlester", "Ada", "Durant",
        "Tahlequah", "Chickasha", "Woodward", "Guthrie", "Weatherford",
        "Choctaw", "Jenks", "Glenpool", "Miami", "Pryor Creek",
        # ── OR — Oregon ──────────────────────────────────────────────────
        "Portland", "Salem", "Eugene", "Gresham", "Hillsboro",
        "Beaverton", "Bend", "Medford", "Springfield", "Corvallis",
        "Albany", "Tigard", "Lake Oswego", "Keizer", "Grants Pass",
        "Oregon City", "McMinnville", "Redmond", "Tualatin", "West Linn",
        "Woodburn", "Forest Grove", "Newberg", "Roseburg", "Wilsonville",
        "Ashland", "Milwaukie", "Coos Bay", "Pendleton", "Klamath Falls",
        "Canby", "Hermiston", "Central Point", "Silverton", "Troutdale",
        "The Dalles", "La Grande", "Dallas", "Lebanon", "Astoria",
        "Prineville", "Baker City", "Newport", "Cottage Grove", "Ontario",
        "Florence", "Seaside", "Lincoln City", "Tillamook", "Brookings",
        # ── PA — Pennsylvania ────────────────────────────────────────────
        "Philadelphia", "Pittsburgh", "Allentown", "Reading", "Scranton",
        "Bethlehem", "Lancaster", "Harrisburg", "York", "Wilkes-Barre",
        "Erie", "Altoona", "State College", "Williamsport", "Easton",
        "Lebanon", "Hazleton", "Chester", "Johnstown", "Norristown",
        "Pottsville", "Carlisle", "Chambersburg", "Hanover", "Gettysburg",
        "Butler", "New Castle", "Meadville", "Oil City", "Warren",
        "Sunbury", "Lock Haven", "Bloomsburg", "Indiana", "Greensburg",
        "Connellsville", "Washington", "West Chester", "Doylestown", "Media",
        "King of Prussia", "Phoenixville", "Pottstown", "Coatesville", "West Mifflin",
        # ── RI — Rhode Island ────────────────────────────────────────────
        "Providence", "Warwick", "Cranston", "Pawtucket", "East Providence",
        "Woonsocket", "Coventry", "Cumberland", "North Providence", "South Kingstown",
        "West Warwick", "Johnston", "North Kingstown", "Newport", "Bristol",
        "Westerly", "Smithfield", "Lincoln", "Central Falls", "Barrington",
        "Narragansett", "Middletown", "Burrillville", "Tiverton", "East Greenwich",
        # ── SC — South Carolina ──────────────────────────────────────────
        "Charleston", "Columbia", "North Charleston", "Mount Pleasant", "Rock Hill",
        "Greenville", "Summerville", "Goose Creek", "Hilton Head Island", "Florence",
        "Spartanburg", "Myrtle Beach", "Sumter", "Aiken", "Anderson",
        "Greer", "Mauldin", "North Augusta", "Conway", "Hanahan",
        "Easley", "Simpsonville", "Beaufort", "Bluffton", "Orangeburg",
        "Gaffney", "Clemson", "Lexington", "Irmo", "Fort Mill",
        "Seneca", "Georgetown", "Hartsville", "Newberry", "Camden",
        "Union", "Laurens", "York", "Walterboro", "Bennettsville",
        # ── SD — South Dakota ────────────────────────────────────────────
        "Sioux Falls", "Rapid City", "Aberdeen", "Brookings", "Watertown",
        "Mitchell", "Yankton", "Huron", "Pierre", "Spearfish",
        "Vermillion", "Brandon", "Sturgis", "Box Elder", "Madison",
        "Belle Fourche", "Harrisburg", "Tea", "Dell Rapids", "Mobridge",
        "Hot Springs", "Lead", "Deadwood", "Custer", "Winner",
        # ── TN — Tennessee ───────────────────────────────────────────────
        "Nashville", "Memphis", "Knoxville", "Chattanooga", "Clarksville",
        "Murfreesboro", "Franklin", "Jackson", "Johnson City", "Bartlett",
        "Hendersonville", "Kingsport", "Collierville", "Smyrna", "Cleveland",
        "Brentwood", "Germantown", "Spring Hill", "Gallatin", "Cookeville",
        "Mount Juliet", "Lebanon", "La Vergne", "Oak Ridge", "Morristown",
        "Maryville", "Bristol", "Shelbyville", "Columbia", "Sevierville",
        "Tullahoma", "Dyersburg", "Lawrenceburg", "Dickson", "Elizabethton",
        "McMinnville", "Athens", "Crossville", "Springfield", "Greeneville",
        "Union City", "Martin", "Paris", "Ripley", "Pigeon Forge",
        "Gatlinburg", "Dayton", "Sweetwater", "Loudon", "Erwin",
        # ── TX — Texas ───────────────────────────────────────────────────
        "Houston", "San Antonio", "Dallas", "Austin", "Fort Worth",
        "El Paso", "Arlington", "Corpus Christi", "Plano", "Laredo",
        "Lubbock", "Garland", "Irving", "Amarillo", "Grand Prairie",
        "Brownsville", "McKinney", "Frisco", "Pasadena", "Mesquite",
        "Killeen", "McAllen", "Midland", "Beaumont", "Denton",
        "Carrollton", "Round Rock", "Abilene", "Pearland", "Richardson",
        "Odessa", "College Station", "Lewisville", "Tyler", "Waco",
        "Allen", "San Angelo", "League City", "Sugar Land", "Edinburg",
        "Mission", "Longview", "Bryan", "Pharr", "Cedar Park",
        "Temple", "Missouri City", "Flower Mound", "North Richland Hills", "Harlingen",
        "Victoria", "New Braunfels", "Conroe", "Cedar Hill", "Texarkana",
        "Pflugerville", "Georgetown", "Mansfield", "San Marcos", "Rowlett",
        "Galveston", "Port Arthur", "Euless", "DeSoto", "Grapevine",
        "Sherman", "Lufkin", "Nacogdoches", "Wichita Falls", "Del Rio",
        "Eagle Pass", "Hereford", "Pampa", "Paris", "Weatherford",
        "Cleburne", "Corsicana", "Stephenville", "Uvalde", "Kerrville",
        "Seguin", "Bastrop", "Boerne", "Marble Falls", "Fredericksburg",
        "Alpine", "Pecos", "Fort Stockton", "Snyder", "Sweetwater",
        # ── UT — Utah ────────────────────────────────────────────────────
        "Salt Lake City", "West Valley City", "Provo", "West Jordan", "Orem",
        "Sandy", "Ogden", "St. George", "Layton", "South Jordan",
        "Lehi", "Millcreek", "Taylorsville", "Logan", "Murray",
        "Draper", "Bountiful", "Riverton", "Roy", "Spanish Fork",
        "Pleasant Grove", "Cottonwood Heights", "Tooele", "Springville", "Eagle Mountain",
        "Cedar City", "Kaysville", "Clearfield", "Holladay", "American Fork",
        "Herriman", "Saratoga Springs", "Midvale", "Syracuse", "Farmington",
        "Clinton", "Heber City", "North Ogden", "Brigham City", "Highland",
        "Payson", "Vernal", "Price", "Richfield", "Moab",
        # ── VT — Vermont ────────────────────────────────────────────────
        "Burlington", "South Burlington", "Rutland", "Barre", "Montpelier",
        "Winooski", "St. Albans", "Newport", "Bennington", "Brattleboro",
        "Milton", "Essex Junction", "Middlebury", "St. Johnsbury", "Vergennes",
        "Morrisville", "Lyndonville", "Northfield", "Swanton", "Woodstock",
        # ── VA — Virginia ────────────────────────────────────────────────
        "Virginia Beach", "Norfolk", "Chesapeake", "Richmond", "Newport News",
        "Alexandria", "Hampton", "Roanoke", "Portsmouth", "Suffolk",
        "Lynchburg", "Harrisonburg", "Leesburg", "Charlottesville", "Danville",
        "Manassas", "Petersburg", "Fredericksburg", "Winchester", "Salem",
        "Staunton", "Waynesboro", "Radford", "Bristol", "Colonial Heights",
        "Blacksburg", "Christiansburg", "Pulaski", "Wytheville", "Lexington",
        "Covington", "Galax", "Norton", "Martinsville", "Hopewell",
        "Fairfax", "Falls Church", "Herndon", "Vienna", "Ashburn",
        "Centreville", "Dale City", "Lake Ridge", "Woodbridge", "Sterling",
        "McLean", "Reston", "Chantilly", "Tysons", "Gainesville",
        # ── WA — Washington ──────────────────────────────────────────────
        "Seattle", "Spokane", "Tacoma", "Vancouver", "Bellevue",
        "Kent", "Everett", "Renton", "Spokane Valley", "Federal Way",
        "Yakima", "Kirkland", "Bellingham", "Kennewick", "Auburn",
        "Pasco", "Marysville", "Redmond", "Lakewood", "Shoreline",
        "Richland", "Sammamish", "Burien", "Olympia", "Lacey",
        "Edmonds", "Puyallup", "Bremerton", "Bothell", "Longview",
        "Lynnwood", "Issaquah", "Wenatchee", "Mount Vernon", "University Place",
        "Walla Walla", "Pullman", "Des Moines", "SeaTac", "Maple Valley",
        "Mercer Island", "Moses Lake", "Oak Harbor", "Ellensburg", "Tukwila",
        "Centralia", "Tumwater", "Anacortes", "Camas", "Cheney",
        "Kelso", "Port Angeles", "Sequim", "Aberdeen", "Shelton",
        # ── WV — West Virginia ───────────────────────────────────────────
        "Charleston", "Huntington", "Morgantown", "Parkersburg", "Wheeling",
        "Weirton", "Fairmont", "Martinsburg", "Beckley", "Clarksburg",
        "South Charleston", "St. Albans", "Vienna", "Bluefield", "Dunbar",
        "Elkins", "Nitro", "Princeton", "Buckhannon", "Keyser",
        "Bridgeport", "Lewisburg", "Grafton", "Point Pleasant", "Ravenswood",
        "Ripley", "Logan", "Summersville", "Weston", "Philippi",
        # ── WI — Wisconsin ──────────────────────────────────────────────
        "Milwaukee", "Madison", "Green Bay", "Kenosha", "Racine",
        "Appleton", "Waukesha", "Eau Claire", "Oshkosh", "Janesville",
        "West Allis", "La Crosse", "Sheboygan", "Wauwatosa", "Fond du Lac",
        "New Berlin", "Wausau", "Brookfield", "Beloit", "Greenfield",
        "Franklin", "Manitowoc", "West Bend", "Sun Prairie", "Fitchburg",
        "Oak Creek", "Menomonee Falls", "Stevens Point", "Muskego", "Mount Pleasant",
        "Superior", "Marshfield", "Wisconsin Rapids", "De Pere", "Burlington",
        "Beaver Dam", "Watertown", "Menasha", "Neenah", "Two Rivers",
        "Whitewater", "Platteville", "River Falls", "Merrill", "Rhinelander",
        "Sturgeon Bay", "Ashland", "Baraboo", "Portage", "Tomah",
        # ── WY — Wyoming ─────────────────────────────────────────────────
        "Cheyenne", "Casper", "Laramie", "Gillette", "Rock Springs",
        "Sheridan", "Green River", "Evanston", "Riverton", "Jackson",
        "Cody", "Rawlins", "Lander", "Torrington", "Powell",
        "Douglas", "Worland", "Buffalo", "Thermopolis", "Wheatland",
        # ── DC — District of Columbia ────────────────────────────────────
        "Washington",
    ]
    for city in all_cities:
        # Must match Kotlin voiceSlug() exactly:
        # lowercase → strip dots → strip apostrophes → replace non-alnum with _ → trim _
        key = city.lower().replace(".", "").replace("'", "")
        key = re.sub(r'[^a-z0-9]+', '_', key).strip('_')
        clips[f"city/{key}"] = f"{city}"
        clips[f"city_in/{key}"] = f"in {city}"

    # ══════════════════════════════════════════════════════════════════════
    # OBSERVATION COUNTS
    # ══════════════════════════════════════════════════════════════════════
    clips["obs_count/1"] = "one station reporting"
    for n in range(2, 21):
        clips[f"obs_count/{n}"] = f"{num_to_words(n)} stations reporting"

    # ══════════════════════════════════════════════════════════════════════
    # STATES
    # ══════════════════════════════════════════════════════════════════════
    for state in ["New Mexico", "Arizona", "Texas", "Colorado", "California",
                  "Nevada", "Utah", "Oklahoma", "Kansas", "Florida",
                  "Oregon", "Washington", "Wyoming", "Montana", "Nebraska"]:
        key = state.lower().replace(" ", "_")
        clips[f"state/{key}"] = f"across {state}"

    return clips


def generate_piper(clips, skip_existing=True):
    total = len(clips)
    done = 0
    skipped = 0
    for key, text in clips.items():
        wav = RAW_DIR / f"{key}.wav"
        wav.parent.mkdir(parents=True, exist_ok=True)
        if skip_existing and wav.exists():
            skipped += 1
            done += 1
            continue
        try:
            subprocess.run([PIPER, "-m", PIPER_MODEL, "-f", str(wav)],
                          input=text.encode(), capture_output=True, timeout=30)
        except Exception as e:
            print(f"  ERROR: {key}: {e}")
        done += 1
        if done % 100 == 0:
            print(f"  Piper: {done}/{total} (skipped {skipped})")
    print(f"Piper done: {done}/{total} ({skipped} skipped)")


if __name__ == "__main__":
    clips = build_manifest()

    if "--manifest-only" in sys.argv or "--dry-run" in sys.argv:
        cats = {}
        for k in clips:
            c = k.split("/")[0]
            cats[c] = cats.get(c, 0) + 1
        print(f"Total clips: {len(clips)}")
        for c, n in sorted(cats.items()):
            print(f"  {c}: {n}")
        if "--manifest-only" in sys.argv:
            with open("clip_manifest_v4.json", "w") as f:
                json.dump(clips, f, indent=2)
            print("Manifest saved to clip_manifest_v4.json")
        sys.exit(0)

    if "--new-only" in sys.argv:
        # Load v3 manifest to skip existing clips
        v3_path = Path("clip_manifest_v3.json")
        if v3_path.exists():
            v3 = set(json.load(open(v3_path)).keys())
            new_clips = {k: v for k, v in clips.items() if k not in v3}
            print(f"Generating {len(new_clips)} NEW clips (skipping {len(v3)} from v3)")
            generate_piper(new_clips)
        else:
            print("No v3 manifest found, generating all")
            generate_piper(clips)
    else:
        print(f"Generating ALL {len(clips)} clips with hfc_male base...")
        generate_piper(clips)
