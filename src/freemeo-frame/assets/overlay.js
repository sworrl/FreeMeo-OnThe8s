/* overlay.js — ES5, compatible with Android 4.4 KitKat (Chrome 30) */
/* Handles: long-press → settings, short-tap → clock/logo modals */

(function () {
    'use strict';

    var pressTimer = null;
    var pressing = false;
    var pressTarget = null;
    var pressTime = 0;
    var tapCooldown = 0; // timestamp — ignore taps until this time

    // ── Touch reticle — expanding ring showing touch feedback ──────────
    var reticle = null;
    var reticleTimer = null;

    function createReticle() {
        if (reticle) return;
        reticle = document.createElement('div');
        reticle.id = 'touch-reticle';
        reticle.style.cssText = 'position:fixed;display:none;pointer-events:none;z-index:2147483647';
        // Append to documentElement (html), not body — ensures it's above everything
        (document.documentElement || document.body).appendChild(reticle);
        console.log('[reticle] created');
    }

    function showReticle(x, y) {
        createReticle();
        console.log('[reticle] show at ' + x + ',' + y);
        // Reset to small size instantly
        reticle.style.cssText = [
            'position:fixed', 'width:24px', 'height:24px',
            'pointer-events:none', 'z-index:2147483647',
            'border-radius:50%', 'border:3px solid rgba(0,229,255,0.9)',
            'box-sizing:border-box', 'background:rgba(0,229,255,0.25)',
            'left:' + x + 'px', 'top:' + y + 'px',
            'margin-left:-12px', 'margin-top:-12px',
            'display:block', 'opacity:1'
        ].join(';');
        // Force reflow then animate expansion
        void reticle.offsetWidth;
        reticle.style['-webkit-transition'] = 'width 0.6s ease-out, height 0.6s ease-out, margin 0.6s ease-out, border-color 0.6s ease-out, background 0.6s ease-out';
        reticle.style.transition = reticle.style['-webkit-transition'];
        reticle.style.width = '60px';
        reticle.style.height = '60px';
        reticle.style.marginLeft = '-30px';
        reticle.style.marginTop = '-30px';
        reticle.style.borderColor = 'rgba(0,255,100,1)';
        reticle.style.background = 'rgba(0,255,100,0.15)';
        // Auto-hide after animation
        if (reticleTimer) clearTimeout(reticleTimer);
        reticleTimer = setTimeout(hideReticle, 700);
    }

    function hideReticle() {
        if (reticleTimer) { clearTimeout(reticleTimer); reticleTimer = null; }
        if (reticle) {
            reticle.style.opacity = '0';
            setTimeout(function () {
                if (reticle) reticle.style.display = 'none';
            }, 200);
        }
    }

    var touchX = 0, touchY = 0;

    // Keyboard long-press state
    var keyLongPressTimer = null;
    var enterDown = false;

    function isInsideBackdrop(el) {
        while (el) {
            if (el.id === 'kiosk-backdrop') return true;
            el = el.parentElement || el.parentNode;
        }
        return false;
    }

    // Walk parents to check for a class match
    function hasAncestorClass(el, cls) {
        while (el) {
            if (el.className && typeof el.className === 'string' && el.className.indexOf(cls) !== -1) return true;
            el = el.parentElement || el.parentNode;
            if (el === document) break;
        }
        return false;
    }

    function isClockTap(el) {
        return hasAncestorClass(el, 'date-time');
    }

    function isLogoTap(el) {
        // Check if element is inside .header .logo
        while (el) {
            if (el.className && typeof el.className === 'string') {
                if (el.className.indexOf('logo') !== -1) {
                    // Verify it's inside a .header
                    var p = el.parentElement || el.parentNode;
                    while (p && p !== document) {
                        if (p.className && typeof p.className === 'string' && p.className.indexOf('header') !== -1) return true;
                        p = p.parentElement || p.parentNode;
                    }
                }
            }
            el = el.parentElement || el.parentNode;
            if (el === document) break;
        }
        return false;
    }

    function isSettingsOpen() {
        var bd = document.getElementById('kiosk-backdrop');
        return bd && bd.className.indexOf('open') !== -1;
    }

    function openSettings() {
        if (window.Android && window.Android.showNativeSettings) {
            window.Android.showNativeSettings();
        } else if (window.openKioskSettings) {
            window.openKioskSettings();
        }
    }

    // Handle a quick tap (< 400ms, no movement)
    function handleTap(target) {
        var tag = target ? (target.tagName || '') + '.' + (target.className || '') : 'null';
        console.log('[tap] handleTap target=' + tag);
        if (isClockTap(target)) {
            console.log('[tap] CLOCK TAP detected');
            if (window.openClockModal) {
                window.openClockModal();
                return true;
            }
        }
        if (isLogoTap(target)) {
            console.log('[tap] LOGO TAP detected');
            if (window.openLogoModal) {
                window.openLogoModal();
                return true;
            }
        }
        console.log('[tap] no match');
        return false;
    }

    function startPress(target) {
        if (isInsideBackdrop(target)) return;
        if (Date.now() < tapCooldown) return; // ignore during cooldown
        pressing = true;
        pressTarget = target;
        pressTime = Date.now();
        pressTimer = setTimeout(function () {
            if (pressing) {
                pressing = false;
                pressTarget = null;
                openSettings();
            }
        }, 600);
    }

    function endPress() {
        if (Date.now() < tapCooldown) {
            console.log('[tap] endPress: cooldown active, ignoring');
            pressing = false;
            pressTarget = null;
            if (pressTimer) { clearTimeout(pressTimer); pressTimer = null; }
            return;
        }
        var elapsed = Date.now() - pressTime;
        var wasQuickTap = pressing && elapsed < 400;
        var target = pressTarget;
        pressing = false;
        pressTarget = null;
        if (pressTimer) { clearTimeout(pressTimer); pressTimer = null; }

        console.log('[tap] endPress: elapsed=' + elapsed + 'ms quick=' + wasQuickTap + ' target=' + (target ? target.tagName + '.' + (target.className||'') : 'null'));

        if (wasQuickTap && target) {
            if (handleTap(target)) {
                tapCooldown = Date.now() + 800;
            }
        }
    }

    function cancelPress() {
        pressing = false;
        pressTarget = null;
        if (pressTimer) { clearTimeout(pressTimer); pressTimer = null; }
    }

    // Touch events — NO touchmove cancel (micro-movements on this touchscreen
    // fire touchmove on every tap, killing all tap detection)
    document.addEventListener('touchstart', function (e) {
        var t = e.touches ? e.touches[0] : e;
        touchX = t.clientX || t.pageX || 0;
        touchY = t.clientY || t.pageY || 0;
        showReticle(touchX, touchY);
        startPress(e.target);
    });
    document.addEventListener('touchend', function (e) {
        hideReticle();
        endPress();
    });
    document.addEventListener('touchcancel', function () {
        hideReticle();
        cancelPress();
    });

    // Mouse events (desktop / D-pad testing)
    document.addEventListener('mousedown', function (e) { startPress(e.target); });
    document.addEventListener('mouseup',   function (e) { endPress(); });

    // Keyboard events
    document.addEventListener('keydown', function (e) {
        var key = e.keyCode || e.which;
        if (!isSettingsOpen() && (key === 37 || key === 38 || key === 39 || key === 40)) {
            e.preventDefault();
        }
        if (key === 13 && !enterDown && !isSettingsOpen()) {
            enterDown = true;
            keyLongPressTimer = setTimeout(function () {
                keyLongPressTimer = null;
                openSettings();
            }, 600);
        }
    });

    document.addEventListener('keyup', function (e) {
        if ((e.keyCode || e.which) === 13) {
            enterDown = false;
            if (keyLongPressTimer) {
                clearTimeout(keyLongPressTimer);
                keyLongPressTimer = null;
            }
        }
    });

    // Bootstrap
    if (window.initSettings)  window.initSettings();
    if (window.initLocation)  window.initLocation();
    if (window.initMusic)     window.initMusic();
    if (window.initCustomize) window.initCustomize();
    if (window.initDisplays)  window.initDisplays();

    console.log('[overlay] On the 8s overlay ready (tap+long-press)');
})();
