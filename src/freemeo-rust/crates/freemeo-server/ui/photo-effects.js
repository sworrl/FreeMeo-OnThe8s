/* photo-effects.js - FreeMeo: OnThe8s Photo Mode Library
 * 20 composition modes (96 variants), 64 GPU-only transitions, 36 Ken Burns presets,
 * 12 living cover-cropped ambient BG drifts, 20 gradient atmosphere washes, and
 * 520 deterministic effect recipes (fx-001..fx-520).
 *
 * Designed for RK312x Android 6.0.1 / Bromite 95 (1 GB RAM, Mali-400):
 * - Zero CSS filter: blur(...) or clip-path animations.
 * - Ambient blur renders via a shared 16x10 -> 32x20 cover-cropped canvas (never stretched).
 * - Transitions & Ken Burns animate strictly transform + opacity on compositor layers.
 */
(function (root) {
  'use strict';

  var MONTHS_SHORT = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];
  var MONTHS_LONG = ['January', 'February', 'March', 'April', 'May', 'June', 'July', 'August', 'September', 'October', 'November', 'December'];
  var DAYS_LONG = ['Sunday', 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday'];
  var DAYS_ABBR = ['SUN', 'MON', 'TUE', 'WED', 'THU', 'FRI', 'SAT'];

  var STAGE_W = 1280;
  var STAGE_H = 800;
  var STAGE_RATIO = STAGE_W / STAGE_H; // 1.6

  // ── Date / Metadata helpers ──
  function parsePhotoDate(name) {
    var s = String(name || '');
    var m = s.match(/(\d{4})[-_](\d{2})[-_](\d{2})/);
    if (m) {
      var y = parseInt(m[1], 10);
      var mo = parseInt(m[2], 10) - 1;
      var d = parseInt(m[3], 10);
      if (y >= 1970 && y <= 2100 && mo >= 0 && mo <= 11 && d >= 1 && d <= 31) {
        return new Date(y, mo, d);
      }
    }
    var pm = s.match(/^ph_(\d{13})_/);
    if (pm) {
      var ms = parseInt(pm[1], 10);
      if (ms > 0) return new Date(ms);
    }
    return null;
  }

  function formatDateShort(date) {
    if (!date) return '';
    return MONTHS_SHORT[date.getMonth()] + ' ' + date.getDate() + ', ' + date.getFullYear();
  }

  function formatDateLong(date) {
    if (!date) return '';
    return MONTHS_LONG[date.getMonth()] + ' ' + date.getDate() + ', ' + date.getFullYear();
  }

  function formatMonthYear(date) {
    if (!date) return '';
    return MONTHS_LONG[date.getMonth()] + ' ' + date.getFullYear();
  }

  function formatMonthYearShort(date) {
    if (!date) return '';
    return MONTHS_SHORT[date.getMonth()].toUpperCase() + ' ' + date.getFullYear();
  }

  function seasonName(date) {
    if (!date) return 'Memories';
    var mo = date.getMonth();
    if (mo === 11 || mo <= 1) return 'Winter';
    if (mo <= 4) return 'Spring';
    if (mo <= 7) return 'Summer';
    return 'Autumn';
  }

  function yearsAgoToday(date, nowRef) {
    if (!date) return '';
    var now = nowRef || new Date();
    if (date.getMonth() === now.getMonth() && date.getDate() === now.getDate()) {
      var diff = now.getFullYear() - date.getFullYear();
      if (diff === 1) return '1 year ago today';
      if (diff > 1) return diff + ' years ago today';
    }
    return '';
  }

  function yearsAgoMonth(date, nowRef) {
    if (!date) return '';
    var exact = yearsAgoToday(date, nowRef);
    if (exact) return exact;
    var now = nowRef || new Date();
    if (date.getMonth() === now.getMonth()) {
      var diff = now.getFullYear() - date.getFullYear();
      if (diff === 1) return '1 year ago this month';
      if (diff > 1) return diff + ' years ago this month';
    }
    return '';
  }

  // ── Exact CENTER_CROP (cover) source rect so ambient BG NEVER stretches ──
  function computeCoverCrop(nw, nh, dstRatio) {
    var ratio = (dstRatio && dstRatio > 0) ? dstRatio : STAGE_RATIO;
    if (!nw || !nh || nw <= 0 || nh <= 0) {
      return { sx: 0, sy: 0, sw: 1, sh: 1 };
    }
    var srcRatio = nw / nh;
    if (srcRatio > ratio) {
      var cropW = nh * ratio;
      var sx = (nw - cropW) * 0.5;
      return { sx: sx, sy: 0, sw: cropW, sh: nh };
    }
    var cropH = nw / ratio;
    var sy = (nh - cropH) * 0.5;
    return { sx: 0, sy: sy, sw: nw, sh: cropH };
  }

  var bgTinyCanvas = null;
  function renderAmbientBg(canvas, img) {
    if (!canvas || !img) return;
    var nw = img.naturalWidth || img.width || 0;
    var nh = img.naturalHeight || img.height || 0;
    if (nw <= 0 || nh <= 0) return;

    var outW = 32;
    var outH = 20;
    if (canvas.width !== outW) canvas.width = outW;
    if (canvas.height !== outH) canvas.height = outH;

    var outCtx = canvas.getContext('2d');
    if (!outCtx) return;

    var crop = computeCoverCrop(nw, nh, outW / outH);
    outCtx.clearRect(0, 0, outW, outH);

    // 2-step bilinear downscale (16x10 -> 32x20) matching BlurBackground.kt for natural soft blur
    if (!bgTinyCanvas && typeof document !== 'undefined' && document.createElement) {
      bgTinyCanvas = document.createElement('canvas');
      bgTinyCanvas.width = 16;
      bgTinyCanvas.height = 10;
    }
    if (bgTinyCanvas) {
      var tctx = bgTinyCanvas.getContext('2d');
      if (tctx) {
        tctx.imageSmoothingEnabled = true;
        tctx.clearRect(0, 0, 16, 10);
        tctx.drawImage(img, crop.sx, crop.sy, crop.sw, crop.sh, 0, 0, 16, 10);
        outCtx.imageSmoothingEnabled = true;
        outCtx.drawImage(bgTinyCanvas, 0, 0, 16, 10, 0, 0, outW, outH);
      } else {
        outCtx.imageSmoothingEnabled = true;
        outCtx.drawImage(img, crop.sx, crop.sy, crop.sw, crop.sh, 0, 0, outW, outH);
      }
    } else {
      outCtx.imageSmoothingEnabled = true;
      outCtx.drawImage(img, crop.sx, crop.sy, crop.sw, crop.sh, 0, 0, outW, outH);
    }

    // Soft darken tint so foreground photos pop cleanly
    outCtx.fillStyle = 'rgba(0, 0, 0, 0.22)';
    outCtx.fillRect(0, 0, outW, outH);
  }

  // ── 12 Living Background Drift Presets (always scale >= 1.16 to hide edges) ──
  var BG_DRIFTS = [
    { id: 'drift-lr',     s0: 1.18, s1: 1.24, x0: -38, y0:   0, x1:  38, y1:   0, r0: -0.6, r1:  0.6 },
    { id: 'drift-rl',     s0: 1.24, s1: 1.18, x0:  38, y0:   0, x1: -38, y1:   0, r0:  0.6, r1: -0.6 },
    { id: 'drift-ud',     s0: 1.18, s1: 1.25, x0:   0, y0: -26, x1:   0, y1:  26, r0:  0.0, r1:  0.8 },
    { id: 'drift-du',     s0: 1.25, s1: 1.18, x0:   0, y0:  26, x1:   0, y1: -26, r0: -0.8, r1:  0.0 },
    { id: 'drift-diag-1', s0: 1.17, s1: 1.26, x0: -42, y0: -24, x1:  42, y1:  24, r0: -1.0, r1:  1.0 },
    { id: 'drift-diag-2', s0: 1.26, s1: 1.17, x0:  42, y0: -24, x1: -42, y1:  24, r0:  1.0, r1: -1.0 },
    { id: 'drift-diag-3', s0: 1.19, s1: 1.27, x0: -36, y0:  22, x1:  36, y1: -22, r0:  0.8, r1: -0.8 },
    { id: 'drift-diag-4', s0: 1.27, s1: 1.19, x0:  36, y0:  22, x1: -36, y1: -22, r0: -1.1, r1:  1.1 },
    { id: 'drift-zoom-in',  s0: 1.16, s1: 1.28, x0: -14, y0:  10, x1:  14, y1: -10, r0: -0.4, r1:  0.4 },
    { id: 'drift-zoom-out', s0: 1.28, s1: 1.16, x0:  14, y0: -10, x1: -14, y1:  10, r0:  0.5, r1: -0.5 },
    { id: 'drift-sway-cw',  s0: 1.22, s1: 1.26, x0: -48, y0: -16, x1:  48, y1:  16, r0: -1.4, r1:  1.4 },
    { id: 'drift-sway-ccw', s0: 1.26, s1: 1.22, x0:  48, y0:  16, x1: -48, y1: -16, r0:  1.4, r1: -1.4 }
  ];

  function applyBgDrift(bgEl, drift, durSec) {
    if (!bgEl || !drift) return;
    var dur = Math.max(6, durSec || 15);
    bgEl.style.transition = 'none';
    bgEl.style.transform = 'translate3d(' + drift.x0 + 'px,' + drift.y0 + 'px,0) scale(' + drift.s0 + ') rotate(' + drift.r0 + 'deg)';
    void bgEl.offsetWidth;
    bgEl.style.transition = 'transform ' + dur + 's linear';
    bgEl.style.transform = 'translate3d(' + drift.x1 + 'px,' + drift.y1 + 'px,0) scale(' + drift.s1 + ') rotate(' + drift.r1 + 'deg)';
  }

  // ── 36 Ken Burns Presets (exact 15 from PhotoSlideshowView.java + 21 cinematic moves) ──
  var KEN_BURNS = [
    // Exact 15 from PhotoSlideshowView.java:238
    { id: 'kb-01', s0: 1.00, s1: 1.08, x0: -0.020, y0:  0.000, x1:  0.020, y1:  0.000, r0:  0.0, r1:  0.0 },
    { id: 'kb-02', s0: 1.08, s1: 1.00, x0:  0.020, y0:  0.000, x1: -0.020, y1:  0.000, r0:  0.0, r1:  0.0 },
    { id: 'kb-03', s0: 1.00, s1: 1.06, x0:  0.000, y0:  0.000, x1:  0.000, y1:  0.000, r0:  0.0, r1:  0.0 },
    { id: 'kb-04', s0: 1.06, s1: 1.00, x0:  0.000, y0:  0.000, x1:  0.000, y1:  0.000, r0:  0.0, r1:  0.0 },
    { id: 'kb-05', s0: 1.05, s1: 1.05, x0: -0.030, y0:  0.000, x1:  0.030, y1:  0.000, r0:  0.0, r1:  0.0 },
    { id: 'kb-06', s0: 1.05, s1: 1.05, x0:  0.030, y0:  0.000, x1: -0.030, y1:  0.000, r0:  0.0, r1:  0.0 },
    { id: 'kb-07', s0: 1.05, s1: 1.05, x0:  0.000, y0: -0.020, x1:  0.000, y1:  0.020, r0:  0.0, r1:  0.0 },
    { id: 'kb-08', s0: 1.05, s1: 1.05, x0:  0.000, y0:  0.020, x1:  0.000, y1: -0.020, r0:  0.0, r1:  0.0 },
    { id: 'kb-09', s0: 1.00, s1: 1.07, x0: -0.020, y0: -0.010, x1:  0.020, y1:  0.010, r0:  0.0, r1:  0.0 },
    { id: 'kb-10', s0: 1.07, s1: 1.00, x0:  0.020, y0:  0.010, x1: -0.020, y1: -0.010, r0:  0.0, r1:  0.0 },
    { id: 'kb-11', s0: 1.00, s1: 1.06, x0:  0.020, y0: -0.010, x1: -0.020, y1:  0.010, r0:  0.0, r1:  0.0 },
    { id: 'kb-12', s0: 1.06, s1: 1.00, x0: -0.020, y0:  0.010, x1:  0.020, y1: -0.010, r0:  0.0, r1:  0.0 },
    { id: 'kb-13', s0: 1.02, s1: 1.08, x0:  0.000, y0:  0.000, x1:  0.000, y1:  0.000, r0:  0.0, r1:  0.0 },
    { id: 'kb-14', s0: 1.00, s1: 1.05, x0:  0.000, y0:  0.010, x1:  0.000, y1: -0.010, r0:  0.0, r1:  0.0 },
    { id: 'kb-15', s0: 1.00, s1: 1.08, x0: -0.010, y0: -0.005, x1:  0.010, y1:  0.005, r0:  0.0, r1:  0.0 },
    // 21 new cinematic moves
    { id: 'kb-16', s0: 1.01, s1: 1.11, x0: -0.018, y0: -0.015, x1:  0.012, y1:  0.010, r0:  0.0, r1:  0.5 },
    { id: 'kb-17', s0: 1.11, s1: 1.01, x0:  0.018, y0: -0.012, x1: -0.012, y1:  0.012, r0:  0.5, r1:  0.0 },
    { id: 'kb-18', s0: 1.01, s1: 1.10, x0:  0.022, y0:  0.014, x1: -0.010, y1: -0.008, r0: -0.4, r1:  0.4 },
    { id: 'kb-19', s0: 1.10, s1: 1.02, x0: -0.022, y0:  0.014, x1:  0.012, y1: -0.010, r0:  0.4, r1: -0.4 },
    { id: 'kb-20', s0: 1.04, s1: 1.04, x0: -0.026, y0:  0.015, x1:  0.026, y1: -0.015, r0: -0.5, r1:  0.5 },
    { id: 'kb-21', s0: 1.04, s1: 1.04, x0:  0.026, y0:  0.015, x1: -0.026, y1: -0.015, r0:  0.5, r1: -0.5 },
    { id: 'kb-22', s0: 1.00, s1: 1.09, x0:  0.000, y0: -0.024, x1:  0.000, y1:  0.012, r0:  0.0, r1:  0.0 },
    { id: 'kb-23', s0: 1.09, s1: 1.00, x0:  0.000, y0:  0.024, x1:  0.000, y1: -0.012, r0:  0.0, r1:  0.0 },
    { id: 'kb-24', s0: 1.02, s1: 1.07, x0: -0.024, y0:  0.000, x1:  0.006, y1: -0.008, r0:  0.6, r1: -0.2 },
    { id: 'kb-25', s0: 1.07, s1: 1.02, x0:  0.024, y0:  0.000, x1: -0.006, y1:  0.008, r0: -0.6, r1:  0.2 },
    { id: 'kb-26', s0: 1.01, s1: 1.05, x0:  0.006, y0: -0.008, x1: -0.006, y1:  0.008, r0: -0.7, r1:  0.7 },
    { id: 'kb-27', s0: 1.05, s1: 1.01, x0: -0.006, y0:  0.008, x1:  0.006, y1: -0.008, r0:  0.7, r1: -0.7 },
    { id: 'kb-28', s0: 1.00, s1: 1.12, x0: -0.015, y0:  0.012, x1:  0.015, y1: -0.012, r0:  0.0, r1:  0.0 },
    { id: 'kb-29', s0: 1.12, s1: 1.00, x0:  0.015, y0: -0.012, x1: -0.015, y1:  0.012, r0:  0.0, r1:  0.0 },
    { id: 'kb-30', s0: 1.03, s1: 1.09, x0:  0.018, y0:  0.000, x1: -0.018, y1:  0.006, r0: -0.3, r1:  0.3 },
    { id: 'kb-31', s0: 1.09, s1: 1.03, x0: -0.018, y0:  0.000, x1:  0.018, y1: -0.006, r0:  0.3, r1: -0.3 },
    { id: 'kb-32', s0: 1.01, s1: 1.06, x0: -0.012, y0: -0.018, x1:  0.012, y1:  0.004, r0: -0.4, r1:  0.0 },
    { id: 'kb-33', s0: 1.06, s1: 1.01, x0:  0.012, y0:  0.018, x1: -0.012, y1: -0.004, r0:  0.4, r1:  0.0 },
    { id: 'kb-34', s0: 1.00, s1: 1.04, x0:  0.000, y0:  0.000, x1:  0.000, y1: -0.008, r0: -0.3, r1:  0.3 },
    { id: 'kb-35', s0: 1.04, s1: 1.00, x0:  0.000, y0: -0.008, x1:  0.000, y1:  0.000, r0:  0.3, r1: -0.3 },
    { id: 'kb-36', s0: 1.03, s1: 1.07, x0:  0.008, y0:  0.010, x1: -0.016, y1: -0.006, r0:  0.0, r1: -0.6 }
  ];

  function applyKenBurns(el, kb, durSec, baseTiltDeg) {
    if (!el || !kb) return;
    var dur = Math.max(5, durSec || 15);
    var tilt = baseTiltDeg || 0;
    var sx = (kb.x0 * STAGE_W).toFixed(1);
    var sy = (kb.y0 * STAGE_H).toFixed(1);
    var ex = (kb.x1 * STAGE_W).toFixed(1);
    var ey = (kb.y1 * STAGE_H).toFixed(1);
    var sr = (tilt + (kb.r0 || 0)).toFixed(2);
    var er = (tilt + (kb.r1 || 0)).toFixed(2);

    el.style.transition = 'none';
    el.style.transform = 'translate3d(' + sx + 'px,' + sy + 'px,0) scale(' + kb.s0 + ') rotate(' + sr + 'deg)';
    void el.offsetWidth;
    el.style.transition = 'transform ' + dur + 's cubic-bezier(0.37, 0, 0.63, 1)';
    el.style.transform = 'translate3d(' + ex + 'px,' + ey + 'px,0) scale(' + kb.s1 + ') rotate(' + er + 'deg)';
  }

  // ── 64 GPU-Only Transitions (all 54 from PhotoSlideshowView.java + 10 new variants) ──
  var TRANSITIONS = [
    { id: 'crossfade',        dur: 900,  ease: 'linear', inFrom: 'opacity:0', outTo: 'opacity:0' },
    { id: 'slide-left',       dur: 900,  ease: 'cubic-bezier(0.42,0,0.58,1)', inFrom: 'transform:translate3d(1280px,0,0)', outTo: 'transform:translate3d(-1280px,0,0)' },
    { id: 'slide-right',      dur: 900,  ease: 'cubic-bezier(0.42,0,0.58,1)', inFrom: 'transform:translate3d(-1280px,0,0)', outTo: 'transform:translate3d(1280px,0,0)' },
    { id: 'slide-up',         dur: 900,  ease: 'cubic-bezier(0.42,0,0.58,1)', inFrom: 'transform:translate3d(0,800px,0)', outTo: 'transform:translate3d(0,-800px,0)' },
    { id: 'slide-down',       dur: 900,  ease: 'cubic-bezier(0.42,0,0.58,1)', inFrom: 'transform:translate3d(0,-800px,0)', outTo: 'transform:translate3d(0,800px,0)' },
    { id: 'zoom-in',          dur: 900,  ease: 'cubic-bezier(0,0,0.58,1)', inFrom: 'transform:scale(0.22);opacity:0', outTo: 'opacity:0' },
    { id: 'zoom-out',         dur: 900,  ease: 'cubic-bezier(0.42,0,1,1)', inFrom: 'opacity:1', outTo: 'transform:scale(1.5);opacity:0', outOnTop: true },
    { id: 'rotate-fade-cw',   dur: 900,  ease: 'cubic-bezier(0,0,0.58,1)', inFrom: 'transform:rotate(90deg) scale(0.9);opacity:0', outTo: 'transform:rotate(-45deg);opacity:0' },
    { id: 'rotate-fade-ccw',  dur: 900,  ease: 'cubic-bezier(0,0,0.58,1)', inFrom: 'transform:rotate(-90deg) scale(0.9);opacity:0', outTo: 'transform:rotate(45deg);opacity:0' },
    { id: 'flip-h',           dur: 900,  ease: 'cubic-bezier(0.42,0,0.58,1)', inFrom: 'transform:scaleX(0.01);opacity:0', outTo: 'transform:scaleX(0.01);opacity:0', twoPhase: true },
    { id: 'shrink-grow',      dur: 900,  ease: 'cubic-bezier(0.42,0,0.58,1)', inFrom: 'transform:scale(0.01);opacity:1', outTo: 'transform:scale(0.01);opacity:0' },
    { id: 'slide-bounce-l',   dur: 950,  ease: 'cubic-bezier(0.18,0.89,0.32,1.28)', inFrom: 'transform:translate3d(-1280px,0,0)', outTo: 'transform:translate3d(1280px,0,0)' },
    { id: 'slide-bounce-r',   dur: 950,  ease: 'cubic-bezier(0.18,0.89,0.32,1.28)', inFrom: 'transform:translate3d(1280px,0,0)', outTo: 'transform:translate3d(-1280px,0,0)' },
    { id: 'diag-br',          dur: 900,  ease: 'cubic-bezier(0,0,0.58,1)', inFrom: 'transform:translate3d(1280px,800px,0)', outTo: 'opacity:0' },
    { id: 'diag-tl',          dur: 900,  ease: 'cubic-bezier(0,0,0.58,1)', inFrom: 'transform:translate3d(-1280px,-800px,0)', outTo: 'opacity:0' },
    { id: 'crossfade-fast',   dur: 450,  ease: 'linear', inFrom: 'opacity:0', outTo: 'opacity:0' },
    { id: 'crossfade-slow',   dur: 1800, ease: 'linear', inFrom: 'opacity:0', outTo: 'opacity:0' },
    { id: 'corner-zoom-tl',   dur: 900,  ease: 'cubic-bezier(0.22,1,0.36,1)', inFrom: 'transform-origin:0% 0%;transform:scale(0.01)', outTo: 'opacity:0' },
    { id: 'push-squeeze-r',   dur: 900,  ease: 'cubic-bezier(0,0,0.58,1)', inFrom: 'transform:translate3d(1280px,0,0)', outTo: 'transform:scale(0.7);opacity:0' },
    { id: 'fade-black',       dur: 950,  ease: 'ease-in-out', inFrom: 'opacity:0', outTo: 'opacity:0', twoPhase: true },
    { id: 'fade-white',       dur: 950,  ease: 'ease-in-out', inFrom: 'opacity:0', outTo: 'opacity:0', twoPhase: true, bgFlash: '#ffffff' },
    { id: 'polaroid-drop-l',  dur: 1260, ease: 'cubic-bezier(0.18,0.89,0.32,1.22)', inFrom: 'transform:translate3d(0,-880px,0) rotate(-22deg) scale(0.85)', outTo: 'opacity:0' },
    { id: 'wipe-l',           dur: 900,  ease: 'cubic-bezier(0,0,0.58,1)', inFrom: 'transform:translate3d(-1280px,0,0)', outTo: 'opacity:1' },
    { id: 'jitter-settle',    dur: 900,  ease: 'cubic-bezier(0.18,0.89,0.32,1.25)', inFrom: 'transform:scale(1.06) rotate(-2deg);opacity:0', outTo: 'opacity:0' },
    { id: 'slide-fade-r',     dur: 900,  ease: 'cubic-bezier(0,0,0.58,1)', inFrom: 'transform:translate3d(1280px,0,0);opacity:0.4', outTo: 'opacity:0' },
    { id: 'slide-fade-l',     dur: 900,  ease: 'cubic-bezier(0,0,0.58,1)', inFrom: 'transform:translate3d(-1280px,0,0);opacity:0.4', outTo: 'opacity:0' },
    { id: 'slide-fade-d',     dur: 900,  ease: 'cubic-bezier(0,0,0.58,1)', inFrom: 'transform:translate3d(0,800px,0);opacity:0.4', outTo: 'opacity:0' },
    { id: 'slide-fade-u',     dur: 900,  ease: 'cubic-bezier(0,0,0.58,1)', inFrom: 'transform:translate3d(0,-800px,0);opacity:0.4', outTo: 'opacity:0' },
    { id: 'corner-zoom-br',   dur: 900,  ease: 'cubic-bezier(0.22,1,0.36,1)', inFrom: 'transform-origin:100% 100%;transform:scale(0.01)', outTo: 'opacity:0' },
    { id: 'corner-zoom-bl',   dur: 900,  ease: 'cubic-bezier(0.22,1,0.36,1)', inFrom: 'transform-origin:0% 100%;transform:scale(0.01)', outTo: 'opacity:0' },
    { id: 'flip-v',           dur: 900,  ease: 'cubic-bezier(0.42,0,0.58,1)', inFrom: 'transform:scaleY(0.01);opacity:0', outTo: 'transform:scaleY(0.01);opacity:0', twoPhase: true },
    { id: 'reveal-pop',       dur: 900,  ease: 'cubic-bezier(0.18,0.89,0.32,1.18)', inFrom: 'transform:scale(0.05);opacity:0', outTo: 'opacity:0' },
    { id: 'stack-slide-l',    dur: 900,  ease: 'cubic-bezier(0.42,0,0.58,1)', inFrom: 'transform:translate3d(-1280px,0,0)', outTo: 'transform:translate3d(448px,0,0);opacity:0' },
    { id: 'stack-slide-r',    dur: 900,  ease: 'cubic-bezier(0.42,0,0.58,1)', inFrom: 'transform:translate3d(1280px,0,0)', outTo: 'transform:translate3d(-448px,0,0);opacity:0' },
    { id: 'rotate-scale-cw',  dur: 950,  ease: 'cubic-bezier(0,0,0.58,1)', inFrom: 'transform:rotate(180deg) scale(0.1);opacity:0', outTo: 'opacity:0' },
    { id: 'rotate-scale-ccw', dur: 950,  ease: 'cubic-bezier(0,0,0.58,1)', inFrom: 'transform:rotate(-180deg) scale(0.1);opacity:0', outTo: 'opacity:0' },
    { id: 'bounce-drop',      dur: 1080, ease: 'cubic-bezier(0.18,0.89,0.32,1.3)', inFrom: 'transform:translate3d(0,-960px,0)', outTo: 'opacity:0' },
    { id: 'swing-in-r',       dur: 950,  ease: 'cubic-bezier(0.22,1,0.36,1)', inFrom: 'transform-origin:0% 50%;transform:rotate(70deg);opacity:0.4', outTo: 'opacity:0' },
    { id: 'swing-in-l',       dur: 950,  ease: 'cubic-bezier(0.22,1,0.36,1)', inFrom: 'transform-origin:100% 50%;transform:rotate(-70deg);opacity:0.4', outTo: 'opacity:0' },
    { id: 'tv-crt-off-on',    dur: 900,  ease: 'ease-in-out', inFrom: 'transform:scaleY(0.01)', outTo: 'transform:scaleY(0.01);opacity:0', twoPhase: true },
    { id: 'curtain-open',     dur: 900,  ease: 'ease-in-out', inFrom: 'transform:scaleX(0.01)', outTo: 'transform:scaleX(0.01);opacity:0', twoPhase: true },
    { id: 'ripple-in',        dur: 900,  ease: 'cubic-bezier(0.22,1,0.36,1)', inFrom: 'transform:scale(1.85);opacity:0', outTo: 'opacity:0' },
    { id: 'passthrough-l',    dur: 900,  ease: 'cubic-bezier(0.42,0,0.58,1)', inFrom: 'transform:translate3d(1280px,0,0)', outTo: 'transform:translate3d(-1280px,0,0)' },
    { id: 'passthrough-r',    dur: 900,  ease: 'cubic-bezier(0.42,0,0.58,1)', inFrom: 'transform:translate3d(-1280px,0,0)', outTo: 'transform:translate3d(1280px,0,0)' },
    { id: 'zoom-punch',       dur: 900,  ease: 'cubic-bezier(0.18,0.89,0.32,1.35)', inFrom: 'transform:scale(0.01)', outTo: 'opacity:0' },
    { id: 'fade-black-fast',  dur: 480,  ease: 'ease-in-out', inFrom: 'opacity:0', outTo: 'opacity:0', twoPhase: true },
    { id: 'crossfade-ultra',  dur: 2400, ease: 'linear', inFrom: 'opacity:0', outTo: 'opacity:0' },
    { id: 'letterbox-reveal', dur: 900,  ease: 'cubic-bezier(0.22,1,0.36,1)', inFrom: 'transform:scaleY(0.02)', outTo: 'opacity:0' },
    { id: 'spin-away-cw',     dur: 900,  ease: 'cubic-bezier(0.42,0,1,1)', inFrom: 'opacity:0', outTo: 'transform:rotate(270deg) scale(0.01);opacity:0', outOnTop: true },
    { id: 'tilt-slide-r',     dur: 900,  ease: 'cubic-bezier(0,0,0.58,1)', inFrom: 'transform:translate3d(1280px,0,0) perspective(1200px) rotateY(-25deg)', outTo: 'opacity:0' },
    { id: 'tilt-slide-l',     dur: 900,  ease: 'cubic-bezier(0,0,0.58,1)', inFrom: 'transform:translate3d(-1280px,0,0) perspective(1200px) rotateY(25deg)', outTo: 'opacity:0' },
    { id: 'bounce-side-r',    dur: 950,  ease: 'cubic-bezier(0.18,0.89,0.32,1.28)', inFrom: 'transform:translate3d(1280px,0,0)', outTo: 'transform:translate3d(-192px,0,0);opacity:0' },
    { id: 'bounce-side-l',    dur: 950,  ease: 'cubic-bezier(0.18,0.89,0.32,1.28)', inFrom: 'transform:translate3d(-1280px,0,0)', outTo: 'transform:translate3d(192px,0,0);opacity:0' },
    { id: 'dream-fade',       dur: 1100, ease: 'ease-in-out', inFrom: 'opacity:0', outTo: 'transform:scale(1.25);opacity:0', bgFlash: '#ffffff' },
    // 10 new smooth GPU transitions
    { id: 'push-left',        dur: 900,  ease: 'cubic-bezier(0.22,1,0.36,1)', inFrom: 'transform:translate3d(1280px,0,0)', outTo: 'transform:translate3d(-1280px,0,0)' },
    { id: 'push-right',       dur: 900,  ease: 'cubic-bezier(0.22,1,0.36,1)', inFrom: 'transform:translate3d(-1280px,0,0)', outTo: 'transform:translate3d(1280px,0,0)' },
    { id: 'push-up',          dur: 900,  ease: 'cubic-bezier(0.22,1,0.36,1)', inFrom: 'transform:translate3d(0,800px,0)', outTo: 'transform:translate3d(0,-800px,0)' },
    { id: 'push-down',        dur: 900,  ease: 'cubic-bezier(0.22,1,0.36,1)', inFrom: 'transform:translate3d(0,-800px,0)', outTo: 'transform:translate3d(0,800px,0)' },
    { id: 'push-squeeze-l',   dur: 900,  ease: 'cubic-bezier(0,0,0.58,1)', inFrom: 'transform:translate3d(-1280px,0,0)', outTo: 'transform:scale(0.7);opacity:0' },
    { id: 'corner-zoom-tr',   dur: 900,  ease: 'cubic-bezier(0.22,1,0.36,1)', inFrom: 'transform-origin:100% 0%;transform:scale(0.01)', outTo: 'opacity:0' },
    { id: 'diag-tr',          dur: 900,  ease: 'cubic-bezier(0,0,0.58,1)', inFrom: 'transform:translate3d(1280px,-800px,0)', outTo: 'opacity:0' },
    { id: 'diag-bl',          dur: 900,  ease: 'cubic-bezier(0,0,0.58,1)', inFrom: 'transform:translate3d(-1280px,800px,0)', outTo: 'opacity:0' },
    { id: 'polaroid-drop-r',  dur: 1260, ease: 'cubic-bezier(0.18,0.89,0.32,1.22)', inFrom: 'transform:translate3d(0,-880px,0) rotate(22deg) scale(0.85)', outTo: 'opacity:0' },
    { id: 'wipe-r',           dur: 900,  ease: 'cubic-bezier(0,0,0.58,1)', inFrom: 'transform:translate3d(1280px,0,0)', outTo: 'opacity:1' }
  ];

  // Parse simple "prop:val;prop:val" into inline styles
  function parseCssPairs(str) {
    var out = {};
    if (!str) return out;
    var parts = str.split(';');
    for (var i = 0; i < parts.length; i++) {
      var kv = parts[i].split(':');
      if (kv.length >= 2) {
        var k = kv[0].trim();
        var v = kv.slice(1).join(':').trim();
        out[k] = v;
      }
    }
    return out;
  }

  function setInlineStyles(el, obj) {
    var keys = Object.keys(obj);
    for (var i = 0; i < keys.length; i++) {
      el.style[keys[i]] = obj[keys[i]];
    }
  }

  var activeTransTimer = null;
  var activePhaseTimer = null;

  function clearTransitionTimers() {
    if (activeTransTimer) { clearTimeout(activeTransTimer); activeTransTimer = null; }
    if (activePhaseTimer) { clearTimeout(activePhaseTimer); activePhaseTimer = null; }
  }

  function applyTransition(inSlot, outSlot, trans, onDone) {
    clearTransitionTimers();
    var tr = trans || TRANSITIONS[0];
    var dur = tr.dur || 900;
    var ease = tr.ease || 'cubic-bezier(0.22,1,0.36,1)';
    var inFrom = parseCssPairs(tr.inFrom);
    var outTo = parseCssPairs(tr.outTo);

    var parentBg = inSlot.parentNode;
    var oldBg = parentBg ? parentBg.style.backgroundColor : '';
    if (tr.bgFlash && parentBg) {
      parentBg.style.backgroundColor = tr.bgFlash;
    }

    inSlot.style.willChange = 'transform, opacity';
    outSlot.style.willChange = 'transform, opacity';
    inSlot.style.transition = 'none';
    outSlot.style.transition = 'none';
    inSlot.style.transformOrigin = inFrom['transform-origin'] || '50% 50%';
    outSlot.style.transformOrigin = '50% 50%';
    inSlot.style.transform = 'translate3d(0,0,0)';
    outSlot.style.transform = 'translate3d(0,0,0)';
    inSlot.style.opacity = '1';
    outSlot.style.opacity = '1';
    setInlineStyles(inSlot, inFrom);

    if (tr.outOnTop) {
      inSlot.className = 'photo-slot exiting-slot';
      outSlot.className = 'photo-slot active-slot';
      inSlot.style.opacity = '1';
      inSlot.style.transform = 'translate3d(0,0,0)';
    } else {
      inSlot.className = 'photo-slot active-slot';
      outSlot.className = 'photo-slot exiting-slot';
    }

    void inSlot.offsetWidth;

    if (tr.twoPhase) {
      var half = Math.round(dur * 0.5);
      outSlot.style.transition = 'transform ' + half + 'ms ' + ease + ', opacity ' + half + 'ms ' + ease;
      setInlineStyles(outSlot, outTo);
      activePhaseTimer = setTimeout(function () {
        activePhaseTimer = null;
        inSlot.style.transition = 'transform ' + half + 'ms ' + ease + ', opacity ' + half + 'ms ' + ease;
        inSlot.style.transform = 'translate3d(0,0,0) scale(1) rotate(0deg)';
        inSlot.style.opacity = '1';
      }, half);
    } else {
      var prop = 'transform ' + dur + 'ms ' + ease + ', opacity ' + dur + 'ms ease';
      inSlot.style.transition = prop;
      outSlot.style.transition = prop;
      inSlot.style.transform = 'translate3d(0,0,0) scale(1) rotate(0deg)';
      inSlot.style.opacity = '1';
      setInlineStyles(outSlot, outTo);
    }

    activeTransTimer = setTimeout(function () {
      activeTransTimer = null;
      if (tr.bgFlash && parentBg) {
        parentBg.style.backgroundColor = oldBg || '#000';
      }
      inSlot.className = 'photo-slot active-slot';
      inSlot.style.transition = 'none';
      inSlot.style.transform = 'none';
      inSlot.style.transformOrigin = '50% 50%';
      inSlot.style.opacity = '1';
      inSlot.style.willChange = 'auto';

      outSlot.className = 'photo-slot';
      outSlot.style.transition = 'none';
      outSlot.style.transform = 'none';
      outSlot.style.transformOrigin = '50% 50%';
      outSlot.style.opacity = '0';
      outSlot.style.willChange = 'auto';

      if (typeof onDone === 'function') onDone();
    }, dur + 80);
  }

  // ── 20 Lightweight CSS Gradient Atmosphere Washes (zero CSS filter) ──
  var ATMOSPHERES = [
    { id: 'atmo-none',         bg: 'none' },
    { id: 'atmo-vignette-soft', bg: 'radial-gradient(ellipse at center, transparent 58%, rgba(0,0,0,0.34) 100%)' },
    { id: 'atmo-vignette-deep', bg: 'radial-gradient(ellipse at center, transparent 42%, rgba(0,0,0,0.56) 100%)' },
    { id: 'atmo-warm-film',     bg: 'linear-gradient(135deg, rgba(255,190,110,0.12) 0%, rgba(0,0,0,0) 55%, rgba(80,40,10,0.18) 100%)' },
    { id: 'atmo-cool-cinema',   bg: 'linear-gradient(180deg, rgba(20,60,120,0.14) 0%, rgba(0,0,0,0) 50%, rgba(10,30,60,0.22) 100%)' },
    { id: 'atmo-golden-leak',   bg: 'radial-gradient(circle at 8% 15%, rgba(255,175,65,0.24) 0%, transparent 48%), radial-gradient(ellipse at center, transparent 60%, rgba(0,0,0,0.28) 100%)' },
    { id: 'atmo-rose-leak',     bg: 'radial-gradient(circle at 92% 85%, rgba(255,105,135,0.20) 0%, transparent 50%), radial-gradient(ellipse at center, transparent 60%, rgba(0,0,0,0.24) 100%)' },
    { id: 'atmo-amber-vintage', bg: 'linear-gradient(160deg, rgba(210,145,60,0.16) 0%, rgba(120,75,30,0.06) 55%, rgba(40,20,8,0.24) 100%)' },
    { id: 'atmo-kodachrome',    bg: 'radial-gradient(circle at 80% 10%, rgba(255,215,120,0.14) 0%, transparent 50%), radial-gradient(circle at 15% 90%, rgba(25,95,125,0.14) 0%, transparent 50%)' },
    { id: 'atmo-sunset-wash',   bg: 'linear-gradient(180deg, rgba(255,130,60,0.14) 0%, transparent 45%, rgba(90,25,85,0.18) 100%)' },
    { id: 'atmo-moonlight',     bg: 'radial-gradient(circle at 50% 0%, rgba(140,185,255,0.16) 0%, transparent 55%), radial-gradient(ellipse at center, transparent 50%, rgba(6,12,32,0.40) 100%)' },
    { id: 'atmo-sepia-soft',    bg: 'linear-gradient(0deg, rgba(95,65,35,0.20) 0%, rgba(165,125,75,0.10) 100%)' },
    { id: 'atmo-noir-shade',    bg: 'radial-gradient(ellipse at center, rgba(255,255,255,0.04) 0%, rgba(0,0,0,0.52) 100%)' },
    { id: 'atmo-cyan-edge',     bg: 'radial-gradient(circle at 0% 100%, rgba(0,210,255,0.14) 0%, transparent 48%), radial-gradient(ellipse at center, transparent 60%, rgba(0,0,0,0.25) 100%)' },
    { id: 'atmo-spotlight',     bg: 'radial-gradient(ellipse at 50% 25%, rgba(255,248,220,0.14) 0%, rgba(0,0,0,0.38) 82%)' },
    { id: 'atmo-prism-corner',  bg: 'linear-gradient(125deg, rgba(255,100,100,0.10) 0%, rgba(255,220,100,0.08) 18%, transparent 40%, rgba(80,190,255,0.10) 100%)' },
    { id: 'atmo-teal-orange',   bg: 'linear-gradient(120deg, rgba(0,145,160,0.16) 0%, transparent 48%, rgba(255,140,40,0.14) 100%)' },
    { id: 'atmo-mint-fresh',    bg: 'linear-gradient(180deg, rgba(110,235,195,0.10) 0%, transparent 50%, rgba(10,45,55,0.16) 100%)' },
    { id: 'atmo-dusk-plum',     bg: 'linear-gradient(135deg, rgba(130,60,150,0.16) 0%, transparent 55%, rgba(20,15,45,0.26) 100%)' },
    { id: 'atmo-warm-glow',     bg: 'radial-gradient(circle at 50% 50%, rgba(255,215,150,0.08) 0%, transparent 55%, rgba(0,0,0,0.30) 100%)' }
  ];

  // ── 20 Detailed Photo Modes / 96 Variants ──
  var MODES = [
    {
      id: 'clean', label: 'Clean', photoCount: 1, weight: 8,
      variants: [
        { id: 'clean-float',    style: 'float',    fullBleed: false },
        { id: 'clean-cinema',   style: 'cinema',   fullBleed: false },
        { id: 'clean-border',   style: 'border',   fullBleed: false },
        { id: 'clean-luminous', style: 'luminous', fullBleed: false }
      ]
    },
    {
      id: 'film', label: 'Film Strip', photoCount: 3, weight: 9,
      variants: [
        { id: 'film-freemeo',     stock: 'FREEMEO  400',     accent: '#d89b44', stripBg: '#121212', hole: '#2a2a2a', tint: 'rgba(255,195,110,0.08)', count: 3 },
        { id: 'film-portra',      stock: 'KODAK PORTRA 400', accent: '#f0b65a', stripBg: '#171412', hole: '#2e2925', tint: 'rgba(255,210,150,0.10)', count: 3 },
        { id: 'film-velvia',      stock: 'FUJI VELVIA 50',   accent: '#5cd68d', stripBg: '#101613', hole: '#243029', tint: 'rgba(80,220,160,0.07)',  count: 4 },
        { id: 'film-hp5',         stock: 'ILFORD HP5 400',   accent: '#cfcfcf', stripBg: '#101010', hole: '#282828', tint: 'rgba(210,210,210,0.09)', count: 3 },
        { id: 'film-cinestill',   stock: 'CINESTILL 800T',   accent: '#ff6454', stripBg: '#131015', hole: '#2d2430', tint: 'rgba(255,95,85,0.09)',   count: 2 },
        { id: 'film-trix',        stock: 'KODAK TRI-X 400',  accent: '#e0d2b0', stripBg: '#11100e', hole: '#2c2924', tint: 'rgba(195,180,145,0.10)', count: 4 },
        { id: 'film-super8',      stock: 'SUPER 8  CINE',    accent: '#f5a623', stripBg: '#1a120a', hole: '#382a18', tint: 'rgba(255,170,60,0.12)',  count: 1 },
        { id: 'film-ektachrome',  stock: 'EKTACHROME  100',  accent: '#6cc8ff', stripBg: '#0c131d', hole: '#1d2b3e', tint: 'rgba(90,185,255,0.08)',  count: 2 }
      ]
    },
    {
      id: 'polaroid', label: 'Polaroid', photoCount: 2, weight: 8,
      variants: [
        { id: 'pol-single',     count: 1, paper: '#faf6ee', ink: '#2c2824', tape: false },
        { id: 'pol-scatter-2',  count: 2, paper: '#f8f4ea', ink: '#2c2824', tape: true  },
        { id: 'pol-scatter-3',  count: 3, paper: '#f7f2e6', ink: '#322b22', tape: true  },
        { id: 'pol-cream-tape', count: 1, paper: '#f4ecda', ink: '#3a3026', tape: true  },
        { id: 'pol-charcoal',   count: 2, paper: '#1f2126', ink: '#e8e4dc', tape: false },
        { id: 'pol-sx70',       count: 1, paper: '#fdfaf3', ink: '#25211c', tape: false, square: true }
      ]
    },
    {
      id: 'gallery', label: 'Gallery Wall', photoCount: 2, weight: 8,
      variants: [
        { id: 'gal-charcoal-gold', wall: '#282c34', frame: '#c9a23f', mat: '#f6f2e8', count: 2 },
        { id: 'gal-sage-walnut',   wall: '#3c4a42', frame: '#5c4028', mat: '#f5f2ea', count: 3 },
        { id: 'gal-slate-silver',  wall: '#2a3342', frame: '#b9c0ca', mat: '#f4f6f8', count: 2 },
        { id: 'gal-burgundy-gold', wall: '#462128', frame: '#d4af37', mat: '#f8f3e6', count: 1 },
        { id: 'gal-navy-brass',    wall: '#1c243b', frame: '#c8a656', mat: '#f5f2e9', count: 3 },
        { id: 'gal-espresso-oak',  wall: '#362c26', frame: '#7d5b3e', mat: '#f7f2e4', count: 4 },
        { id: 'gal-taupe-ebony',   wall: '#4c4640', frame: '#1d1d20', mat: '#f4f1ea', count: 2 },
        { id: 'gal-cream-champ',   wall: '#e6e0d4', frame: '#b59a6a', mat: '#fffdf8', count: 1, darkInk: true }
      ]
    },
    {
      id: 'scrapbook', label: 'Scrapbook', photoCount: 2, weight: 7,
      variants: [
        { id: 'sb-kraft',   bg: '#cbb58d', line: 'rgba(65,48,28,0.16)', ink: '#3b2e1e', count: 2 },
        { id: 'sb-linen',   bg: '#e6ddd0', line: 'rgba(90,78,60,0.12)', ink: '#342c24', count: 3 },
        { id: 'sb-graph',   bg: '#f2efe6', line: 'rgba(70,115,155,0.18)', ink: '#2c3d4f', count: 2, grid: true },
        { id: 'sb-cream',   bg: '#f5ead6', line: 'rgba(130,90,55,0.14)', ink: '#423022', count: 1 },
        { id: 'sb-dark',    bg: '#2c2623', line: 'rgba(255,235,205,0.10)', ink: '#f2e8d6', count: 2 },
        { id: 'sb-ledger',  bg: '#e9e2cc', line: 'rgba(120,85,55,0.18)', ink: '#382a1e', count: 3 }
      ]
    },
    {
      id: 'booth', label: 'Photo Booth', photoCount: 4, weight: 6,
      variants: [
        { id: 'booth-classic',  wall: '#8c6d4a', paper: '#f7f5f0', ink: '#2a2a2a', pin: '#d64545', count: 3 },
        { id: 'booth-vintage',  wall: '#4d3a2c', paper: '#efe4cc', ink: '#3b2e1e', pin: '#c9a23f', count: 4 },
        { id: 'booth-cork',     wall: '#9c7850', paper: '#faf8f2', ink: '#222222', pin: '#3b82f6', count: 3 },
        { id: 'booth-neon',     wall: '#19142b', paper: '#f4f0ff', ink: '#2b1b4a', pin: '#ff52a8', count: 4 }
      ]
    },
    {
      id: 'magazine', label: 'Magazine', photoCount: 1, weight: 7, fullBleed: true,
      variants: [
        { id: 'mag-ot8',       masthead: "ON THE 8'S",   accent: '#f5f0df', sub: 'SPECIAL EDITION' },
        { id: 'mag-life',      masthead: 'LIFE & TIMES', accent: '#ffffff', sub: 'FAMILY ARCHIVE' },
        { id: 'mag-weekend',   masthead: 'WEEKEND',      accent: '#ffe082', sub: 'FIELD NOTES' },
        { id: 'mag-chronicle', masthead: 'CHRONICLE',    accent: '#f5ead6', sub: 'MOMENTS' },
        { id: 'mag-archive',   masthead: 'ARCHIVE',      accent: '#d8e8ff', sub: 'COLLECTION' },
        { id: 'mag-voyager',   masthead: 'VOYAGER',      accent: '#ffd8b0', sub: 'JOURNAL' }
      ]
    },
    {
      id: 'calendar', label: 'Wall Calendar', photoCount: 1, weight: 6,
      variants: [
        { id: 'cal-ivory',    bg: '#1c1e22', page: '#faf7f0', ink: '#222222', accent: '#c63b3b' },
        { id: 'cal-kraft',    bg: '#2b241d', page: '#f3ead6', ink: '#2e241b', accent: '#b85a24' },
        { id: 'cal-midnight', bg: '#0c1220', page: '#eef2f7', ink: '#182438', accent: '#2b6cb0' },
        { id: 'cal-forest',   bg: '#16201a', page: '#f6f4ec', ink: '#1e2c22', accent: '#2f855a' }
      ]
    },
    {
      id: 'collage', label: 'Collage', photoCount: 3, weight: 8, fullBleed: true,
      variants: [
        { id: 'col-2-side',    layout: '2-side',    count: 2 },
        { id: 'col-2-stack',   layout: '2-stack',   count: 2 },
        { id: 'col-3-left',    layout: '3-left',    count: 3 },
        { id: 'col-3-right',   layout: '3-right',   count: 3 },
        { id: 'col-3-top',     layout: '3-top',     count: 3 },
        { id: 'col-4-grid',    layout: '4-grid',    count: 4 },
        { id: 'col-2-offset',  layout: '2-offset',  count: 2 },
        { id: 'col-3-triptych',layout: '3-triptych',count: 3 }
      ]
    },
    {
      id: 'pip', label: 'Picture in Picture', photoCount: 2, weight: 5, fullBleed: true,
      variants: [
        { id: 'pip-tl', corner: 'tl', border: '#ffffff' },
        { id: 'pip-bl', corner: 'bl', border: '#ffffff' },
        { id: 'pip-tr', corner: 'tr', border: '#f5e6c8' },
        { id: 'pip-br', corner: 'br', border: '#f5e6c8' }
      ]
    },
    {
      id: 'thennow', label: 'Then & Now', photoCount: 2, weight: 5,
      variants: [
        { id: 'tn-dark',  bg: '#10141c', frame: '#f2ece0' },
        { id: 'tn-warm',  bg: '#1f1812', frame: '#efe2c8' }
      ]
    },
    {
      id: 'postcard', label: 'Postcard', photoCount: 1, weight: 5,
      variants: [
        { id: 'pc-airmail',   stamp: '#c63b3b', label: 'PAR AVION' },
        { id: 'pc-linen',     stamp: '#2b6cb0', label: 'GREETINGS' },
        { id: 'pc-seaside',   stamp: '#2a9d8f', label: 'WISH YOU WERE HERE' },
        { id: 'pc-route66',   stamp: '#d97706', label: 'POST CARD' }
      ]
    },
    {
      id: 'slide', label: '35mm Slide', photoCount: 1, weight: 5,
      variants: [
        { id: 'sl-kodachrome', label: 'KODACHROME 64',  mount: '#f5f1e6', stripe: '#d43f2b' },
        { id: 'sl-ektachrome', label: 'EKTACHROME 100', mount: '#f2f5fa', stripe: '#2563eb' },
        { id: 'sl-fujichrome', label: 'FUJICHROME 50',  mount: '#f0f7f2', stripe: '#16a34a' },
        { id: 'sl-agfachrome', label: 'AGFACHROME 100', mount: '#f7f3eb', stripe: '#d97706' }
      ]
    },
    {
      id: 'vhs', label: 'VHS Camcorder', photoCount: 1, weight: 5, fullBleed: true,
      variants: [
        { id: 'vhs-play',    modeText: 'PLAY \u25B6', speed: 'SP', color: '#f4f4f4' },
        { id: 'vhs-amber',   modeText: 'REC \u25CF',  speed: 'LP', color: '#ffd54f' },
        { id: 'vhs-green',   modeText: 'PLAY \u25B6', speed: 'EP', color: '#90ee90' },
        { id: 'vhs-cyan',    modeText: 'STILL \u275A\u275A', speed: 'SP', color: '#7fe7ff' }
      ]
    },
    {
      id: 'contact', label: 'Contact Sheet', photoCount: 4, weight: 5,
      variants: [
        { id: 'ct-ilford', stock: 'ILFORD PROOF',   mark: '#e53e3e' },
        { id: 'ct-kodak',  stock: 'KODAK CONTACT',  mark: '#f6ad55' },
        { id: 'ct-fuji',   stock: 'FUJI ARCHIVE',   mark: '#63b3ed' }
      ]
    },
    {
      id: 'newsprint', label: 'Gazette', photoCount: 1, weight: 4,
      variants: [
        { id: 'np-daily',   title: 'THE DAILY CHRONICLE', paper: '#ece6d6' },
        { id: 'np-sunday',  title: 'SUNDAY GAZETTE',      paper: '#f0ebd9' },
        { id: 'np-tribune', title: 'EVENING TRIBUNE',     paper: '#e6dfd0' }
      ]
    },
    {
      id: 'glass', label: 'Glass Shadowbox', photoCount: 1, weight: 5,
      variants: [
        { id: 'gl-brass',  pin: '#d4af37', rim: 'rgba(255,255,255,0.45)' },
        { id: 'gl-silver', pin: '#cbd5e1', rim: 'rgba(226,232,240,0.45)' },
        { id: 'gl-copper', pin: '#d4825a', rim: 'rgba(255,220,190,0.42)' },
        { id: 'gl-frosted',pin: '#94a3b8', rim: 'rgba(255,255,255,0.38)' }
      ]
    },
    {
      id: 'marquee', label: 'Art Deco', photoCount: 1, weight: 5,
      variants: [
        { id: 'mq-gold',    trim: '#d4af37', inner: '#181410' },
        { id: 'mq-emerald', trim: '#c8a656', inner: '#0f1f1a' },
        { id: 'mq-navy',    trim: '#e0c078', inner: '#10182b' },
        { id: 'mq-crimson', trim: '#e0b868', inner: '#241016' }
      ]
    },
    {
      id: 'cyanotype', label: 'Cyanotype', photoCount: 1, weight: 4,
      variants: [
        { id: 'cy-classic',  bg: '#102a52', ink: '#cfe6ff' },
        { id: 'cy-deep',     bg: '#0c1f3d', ink: '#b8dcff' },
        { id: 'cy-cobalt',   bg: '#16386b', ink: '#e0f0ff' }
      ]
    },
    {
      id: 'triptych', label: 'Triptych Split', photoCount: 1, weight: 5,
      variants: [
        { id: 'tp-clean',  frame: '#111111', gap: 14 },
        { id: 'tp-ivory',  frame: '#f5f1e6', gap: 12 },
        { id: 'tp-brass',  frame: '#231f1a', gap: 10, accent: '#d4af37' }
      ]
    }
  ];

  // Flatten variants for deterministic 520-recipe generation
  var ALL_VARIANTS = [];
  for (var mi = 0; mi < MODES.length; mi++) {
    var modeDef = MODES[mi];
    for (var vi = 0; vi < modeDef.variants.length; vi++) {
      ALL_VARIANTS.push({
        mode: modeDef,
        variant: modeDef.variants[vi],
        weight: modeDef.weight || 5
      });
    }
  }

  // Deterministic 520 unique recipes using coprime strides so every recipe is distinct
  var CATALOG_SIZE = 520;
  var EFFECT_CATALOG = [];
  for (var i = 0; i < CATALOG_SIZE; i++) {
    var mv = ALL_VARIANTS[i % ALL_VARIANTS.length];
    var tr = TRANSITIONS[(i * 7 + Math.floor(i / ALL_VARIANTS.length) * 13) % TRANSITIONS.length];
    var kb = KEN_BURNS[(i * 5 + Math.floor(i / 17) * 11) % KEN_BURNS.length];
    var bg = BG_DRIFTS[(i * 5 + 3) % BG_DRIFTS.length];
    var at = ATMOSPHERES[(i * 3 + Math.floor(i / 13) * 7) % ATMOSPHERES.length];
    var idNum = String(i + 1);
    while (idNum.length < 3) idNum = '0' + idNum;
    EFFECT_CATALOG.push({
      id: 'fx-' + idNum,
      name: mv.mode.label + ' / ' + mv.variant.id,
      modeId: mv.mode.id,
      variantId: mv.variant.id,
      variant: mv.variant,
      photoCount: (mv.variant.count || mv.mode.photoCount || 1),
      fullBleed: !!mv.mode.fullBleed,
      transitionId: tr.id,
      transition: tr,
      kbId: kb.id,
      kb: kb,
      bgDriftId: bg.id,
      bgDrift: bg,
      atmoId: at.id,
      atmo: at
    });
  }

  // ── Shuffle-Bag Picker ──
  var shuffleBag = [];
  var lastModeId = '';

  function refillBag() {
    shuffleBag = [];
    for (var idx = 0; idx < EFFECT_CATALOG.length; idx++) {
      shuffleBag.push(idx);
    }
    for (var j = shuffleBag.length - 1; j > 0; j--) {
      var k = Math.floor(Math.random() * (j + 1));
      var tmp = shuffleBag[j];
      shuffleBag[j] = shuffleBag[k];
      shuffleBag[k] = tmp;
    }
  }

  function pickNextEffect(opts) {
    var options = opts || {};
    var poolLen = Math.max(1, options.poolLength || 1);
    if (shuffleBag.length === 0) refillBag();

    for (var attempt = 0; attempt < 24 && shuffleBag.length > 0; attempt++) {
      var candIdx = shuffleBag.pop();
      var fx = EFFECT_CATALOG[candIdx];
      if (fx.photoCount > 1 && poolLen < 2) continue;
      if (fx.modeId === lastModeId && attempt < 10) {
        shuffleBag.unshift(candIdx);
        continue;
      }
      lastModeId = fx.modeId;
      return fx;
    }
    lastModeId = EFFECT_CATALOG[0].modeId;
    return EFFECT_CATALOG[0];
  }

  function getEffectByMode(modeId, variantId) {
    for (var idx = 0; idx < EFFECT_CATALOG.length; idx++) {
      var fx = EFFECT_CATALOG[idx];
      if (fx.modeId === modeId && (!variantId || fx.variantId === variantId)) {
        return fx;
      }
    }
    return EFFECT_CATALOG[0];
  }

  // ── DOM Helper Builders ──
  function mk(tag, cls, text) {
    var el = document.createElement(tag);
    if (cls) el.className = cls;
    if (text !== undefined && text !== null) el.textContent = String(text);
    return el;
  }

  function mkImg(url, cls) {
    var img = document.createElement('img');
    if (cls) img.className = cls;
    img.alt = '';
    img.decoding = 'sync';
    img.loading = 'eager';
    img.src = url;
    return img;
  }

  function pad2(n) { return n < 10 ? '0' + n : '' + n; }

  function pickWashiColor(idx) {
    var colors = [
      'rgba(245,232,185,0.74)',
      'rgba(232,204,212,0.72)',
      'rgba(196,225,214,0.72)',
      'rgba(210,224,242,0.72)',
      'rgba(240,214,174,0.72)'
    ];
    return colors[idx % colors.length];
  }

  function addTape(parent, cls, color) {
    var t = mk('div', 'fx-tape ' + cls);
    if (color) t.style.background = color;
    parent.appendChild(t);
  }

  function buildSprocketRow(cls, holeColor) {
    var row = mk('div', 'fx-film-sprockets ' + cls);
    for (var s = 0; s < 26; s++) {
      var h = mk('span', 'fx-film-hole');
      if (holeColor) h.style.background = holeColor;
      row.appendChild(h);
    }
    return row;
  }

  function makeSafePhotos(photos, count) {
    var list = (photos && photos.length) ? photos : [];
    if (list.length === 0) return [];
    var out = [];
    for (var i = 0; i < count; i++) {
      out.push(list[i % list.length]);
    }
    return out;
  }

  // Build scene DOM for any of the 20 modes
  function buildSceneDom(sceneEl, effect, photos, opts) {
    if (!sceneEl) return { fullBleed: false, kenBurnsTarget: null, tiltDeg: 0 };
    sceneEl.innerHTML = '';
    var v = effect.variant || {};
    var o = opts || {};
    var clockPos = String(o.clockPosition || 'Top-Right').toLowerCase();
    var p0 = photos && photos[0] ? photos[0] : { name: '', url: '' };
    var d0 = parsePhotoDate(p0.name) || new Date();
    var dateStr = formatDateShort(parsePhotoDate(p0.name));
    var kbTarget = null;
    var tiltDeg = 0;
    var fullBleed = !!effect.fullBleed;

    var mode = effect.modeId;

    if (mode === 'clean') {
      var wrap = mk('div', 'fx-center-wrap');
      var card = mk('div', 'fx-clean-card fx-clean-' + v.style + ' photo-content-bounds');
      var img = mkImg(p0.url, 'fx-photo-img');
      card.appendChild(img);
      if (dateStr) {
        card.appendChild(mk('div', 'fx-clean-date', dateStr));
      }
      wrap.appendChild(card);
      sceneEl.appendChild(wrap);
      kbTarget = card;
    } else if (mode === 'film') {
      var fCount = Math.min(v.count || 3, Math.max(1, photos.length));
      var fPhotos = makeSafePhotos(photos, fCount);
      var fWrap = mk('div', 'fx-center-wrap');
      var strip = mk('div', 'fx-film-strip photo-content-bounds');
      strip.style.background = v.stripBg || '#121212';
      strip.appendChild(buildSprocketRow('top', v.hole));

      var headerBar = mk('div', 'fx-film-edge top');
      headerBar.style.color = v.accent || '#d89b44';
      var dMin = parsePhotoDate(fPhotos[0].name);
      var dMax = parsePhotoDate(fPhotos[fPhotos.length - 1].name);
      var rangeTxt = dMin ? (dMax && dMax.getTime() !== dMin.getTime() && formatMonthYearShort(dMin) !== formatMonthYearShort(dMax)
        ? (formatMonthYearShort(dMin) + ' - ' + formatMonthYearShort(dMax))
        : formatMonthYearShort(dMin)) : v.stock;
      headerBar.appendChild(mk('span', '', rangeTxt));
      headerBar.appendChild(mk('span', '', v.stock));
      strip.appendChild(headerBar);

      var framesRow = mk('div', 'fx-film-frames fx-film-count-' + fCount);
      for (var fi = 0; fi < fCount; fi++) {
        var fCell = mk('div', 'fx-film-cell');
        fCell.appendChild(mkImg(fPhotos[fi].url, 'fx-cover-img'));
        var tintEl = mk('div', 'fx-film-tint');
        if (v.tint) tintEl.style.background = v.tint;
        fCell.appendChild(tintEl);
        var fd = parsePhotoDate(fPhotos[fi].name);
        var fNum = pad2(fi + 1) + (fd ? (' \u00b7 ' + fd.getFullYear()) : '');
        var fCap = mk('div', 'fx-film-num', fNum);
        fCap.style.color = v.accent || '#d89b44';
        fCell.appendChild(fCap);
        framesRow.appendChild(fCell);
      }
      strip.appendChild(framesRow);
      strip.appendChild(buildSprocketRow('bottom', v.hole));
      fWrap.appendChild(strip);
      sceneEl.appendChild(fWrap);
      kbTarget = strip;
      tiltDeg = (Math.random() * 2) - 1;
    } else if (mode === 'polaroid') {
      var polCount = Math.min(v.count || 1, Math.max(1, photos.length));
      var polPhotos = makeSafePhotos(photos, polCount);
      var polStage = mk('div', 'fx-scatter-stage photo-content-bounds');
      var layouts = polCount === 1
        ? [{ l: 50, t: 50, w: v.square ? 560 : 620, r: (Math.random() * 4) - 2 }]
        : (polCount === 2
          ? [{ l: 33, t: 51, w: 460, r: -4.5 }, { l: 66, t: 49, w: 440, r: 4.0 }]
          : [{ l: 22, t: 52, w: 370, r: -5.5 }, { l: 50, t: 46, w: 390, r: 1.5 }, { l: 77, t: 53, w: 360, r: 5.0 }]);
      for (var pi = 0; pi < polCount; pi++) {
        var pl = layouts[pi];
        var pCard = mk('div', 'fx-polaroid-card' + (v.square ? ' square' : ''));
        pCard.style.background = v.paper || '#faf6ee';
        pCard.style.color = v.ink || '#2c2824';
        pCard.style.width = pl.w + 'px';
        pCard.style.left = pl.l + '%';
        pCard.style.top = pl.t + '%';
        pCard.style.transform = 'translate(-50%,-50%) rotate(' + pl.r + 'deg)';
        var pWin = mk('div', 'fx-polaroid-win');
        pWin.appendChild(mkImg(polPhotos[pi].url, 'fx-cover-img'));
        pCard.appendChild(pWin);
        var pd = parsePhotoDate(polPhotos[pi].name);
        var capWrap = mk('div', 'fx-polaroid-cap');
        capWrap.textContent = formatDateShort(pd) || 'Memories';
        pCard.appendChild(capWrap);
        var ago = yearsAgoToday(pd);
        if (ago) pCard.appendChild(mk('div', 'fx-polaroid-ago', ago));
        if (v.tape) addTape(pCard, pi % 2 === 0 ? 'tl' : 'tr', pickWashiColor(pi + 1));
        polStage.appendChild(pCard);
      }
      sceneEl.appendChild(polStage);
      kbTarget = polStage;
    } else if (mode === 'gallery') {
      var gCount = Math.min(v.count || 2, Math.max(1, photos.length));
      var gPhotos = makeSafePhotos(photos, gCount);
      var wall = mk('div', 'fx-gallery-wall photo-content-bounds');
      wall.style.background = v.wall || '#282c34';
      wall.appendChild(mk('div', 'fx-gallery-spotlight'));
      var gBoxes = gCount === 1
        ? [[22, 10, 56, 80]]
        : (gCount === 2
          ? [[7, 17, 40, 66], [53, 21, 40, 58]]
          : (gCount === 3
            ? [[5, 13, 41, 74], [51, 9, 43, 38], [51, 52, 43, 39]]
            : [[5, 10, 42, 37], [53, 10, 42, 37], [5, 53, 42, 37], [53, 53, 42, 37]]));
      for (var gi = 0; gi < gCount; gi++) {
        var gb = gBoxes[gi];
        var gFrame = mk('div', 'fx-gallery-frame');
        gFrame.style.left = gb[0] + '%';
        gFrame.style.top = gb[1] + '%';
        gFrame.style.width = gb[2] + '%';
        gFrame.style.height = gb[3] + '%';
        gFrame.style.borderColor = v.frame || '#c9a23f';
        gFrame.style.background = v.mat || '#f6f2e8';
        var gInner = mk('div', 'fx-gallery-inner');
        gInner.appendChild(mkImg(gPhotos[gi].url, 'fx-cover-img'));
        gInner.appendChild(mk('div', 'fx-gallery-glare'));
        gFrame.appendChild(gInner);
        var gd = parsePhotoDate(gPhotos[gi].name);
        if (gd) gFrame.appendChild(mk('div', 'fx-gallery-plaque', MONTHS_LONG[gd.getMonth()] + ' ' + gd.getFullYear()));
        wall.appendChild(gFrame);
      }
      sceneEl.appendChild(wall);
      fullBleed = true;
      kbTarget = wall;
    } else if (mode === 'scrapbook') {
      var sCount = Math.min(v.count || 2, Math.max(1, photos.length));
      var sPhotos = makeSafePhotos(photos, sCount);
      var sb = mk('div', 'fx-scrapbook-wall photo-content-bounds');
      sb.style.backgroundColor = v.bg || '#cbb58d';
      sb.style.color = v.ink || '#3b2e1e';
      if (v.grid) {
        sb.style.backgroundImage = 'linear-gradient(to right,' + v.line + ' 1px,transparent 1px),linear-gradient(to bottom,' + v.line + ' 1px,transparent 1px)';
        sb.style.backgroundSize = '36px 36px';
      } else {
        sb.style.backgroundImage = 'repeating-linear-gradient(to bottom,transparent 0 52px,' + v.line + ' 52px 54px)';
      }
      sb.appendChild(mk('div', 'fx-scrapbook-title', formatMonthYear(d0) || 'Scrapbook'));
      var sBoxes = sCount === 1
        ? [{ l: 50, t: 54, w: 620, r: -1.8 }]
        : (sCount === 2
          ? [{ l: 33, t: 54, w: 480, r: -3.2 }, { l: 69, t: 50, w: 430, r: 3.4 }]
          : [{ l: 24, t: 53, w: 380, r: -4.0 }, { l: 53, t: 45, w: 370, r: 2.2 }, { l: 78, t: 58, w: 350, r: -2.6 }]);
      for (var si = 0; si < sCount; si++) {
        var sl = sBoxes[si];
        var sCard = mk('div', 'fx-scrapbook-card');
        sCard.style.width = sl.w + 'px';
        sCard.style.left = sl.l + '%';
        sCard.style.top = sl.t + '%';
        sCard.style.transform = 'translate(-50%,-50%) rotate(' + sl.r + 'deg)';
        var sWin = mk('div', 'fx-scrapbook-win');
        sWin.appendChild(mkImg(sPhotos[si].url, 'fx-cover-img'));
        sCard.appendChild(sWin);
        var sd = parsePhotoDate(sPhotos[si].name);
        sCard.appendChild(mk('div', 'fx-scrapbook-cap', formatDateShort(sd) || 'Remembered'));
        addTape(sCard, 'tl', pickWashiColor(si));
        addTape(sCard, 'tr', pickWashiColor(si + 2));
        sb.appendChild(sCard);
      }
      sceneEl.appendChild(sb);
      fullBleed = true;
      kbTarget = sb;
    } else if (mode === 'booth') {
      var bCount = Math.min(v.count || 3, Math.max(1, photos.length));
      var bPhotos = makeSafePhotos(photos, bCount);
      var bWall = mk('div', 'fx-center-wrap');
      var bStrip = mk('div', 'fx-booth-strip photo-content-bounds');
      bStrip.style.background = v.paper || '#f7f5f0';
      bStrip.style.color = v.ink || '#2a2a2a';
      var pin = mk('div', 'fx-booth-pin');
      pin.style.background = v.pin || '#d64545';
      bStrip.appendChild(pin);
      bStrip.appendChild(mk('div', 'fx-booth-title', 'PHOTO BOOTH'));
      bStrip.appendChild(mk('div', 'fx-booth-date', formatDateLong(d0)));
      var bFrames = mk('div', 'fx-booth-frames');
      for (var bi = 0; bi < bCount; bi++) {
        var bf = mk('div', 'fx-booth-cell');
        bf.appendChild(mkImg(bPhotos[bi].url, 'fx-cover-img'));
        bFrames.appendChild(bf);
      }
      bStrip.appendChild(bFrames);
      bWall.appendChild(bStrip);
      sceneEl.appendChild(bWall);
      kbTarget = bStrip;
      tiltDeg = (Math.random() * 4) - 2;
    } else if (mode === 'magazine') {
      var mag = mk('div', 'fx-mag-wrap photo-content-bounds');
      mag.appendChild(mkImg(p0.url, 'fx-cover-img'));
      mag.appendChild(mk('div', 'fx-mag-scrim-top'));
      mag.appendChild(mk('div', 'fx-mag-scrim-bot'));
      var mTop = mk('div', 'fx-mag-top');
      var mHead = mk('div', 'fx-mag-masthead', v.masthead || "ON THE 8'S");
      mHead.style.color = v.accent || '#f5f0df';
      mTop.appendChild(mHead);
      mTop.appendChild(mk('div', 'fx-mag-date', (formatMonthYear(d0) || v.sub).toUpperCase()));
      mag.appendChild(mTop);
      var mBot = mk('div', 'fx-mag-bot');
      var mSeason = (seasonName(d0) + ' ' + d0.getFullYear()).toUpperCase();
      var mTitle = mk('div', 'fx-mag-headline', mSeason);
      mTitle.style.color = v.accent || '#f5f0df';
      mBot.appendChild(mTitle);
      mBot.appendChild(mk('div', 'fx-mag-sub', yearsAgoToday(d0) || (DAYS_LONG[d0.getDay()] + ', ' + formatDateLong(d0))));
      mag.appendChild(mBot);
      sceneEl.appendChild(mag);
      fullBleed = true;
      kbTarget = mag;
    } else if (mode === 'calendar') {
      var calWrap = mk('div', 'fx-center-wrap');
      var page = mk('div', 'fx-cal-page photo-content-bounds');
      page.style.background = v.page || '#faf7f0';
      page.style.color = v.ink || '#222222';
      var rings = mk('div', 'fx-cal-rings');
      for (var ri = 0; ri < 14; ri++) {
        var ring = mk('span', 'fx-cal-hole');
        ring.style.background = v.bg || '#1c1e22';
        rings.appendChild(ring);
      }
      page.appendChild(rings);
      var calPhoto = mk('div', 'fx-cal-photo');
      calPhoto.appendChild(mkImg(p0.url, 'fx-cover-img'));
      page.appendChild(calPhoto);
      var calHdr = mk('div', 'fx-cal-hdr');
      calHdr.appendChild(mk('span', 'fx-cal-month', MONTHS_LONG[d0.getMonth()].toUpperCase()));
      var yrEl = mk('span', 'fx-cal-year', String(d0.getFullYear()));
      yrEl.style.color = v.accent || '#c63b3b';
      calHdr.appendChild(yrEl);
      page.appendChild(calHdr);
      var grid = mk('div', 'fx-cal-grid');
      for (var di = 0; di < 7; di++) {
        grid.appendChild(mk('div', 'fx-cal-dow', DAYS_ABBR[di]));
      }
      var firstDow = new Date(d0.getFullYear(), d0.getMonth(), 1).getDay();
      var daysInMo = new Date(d0.getFullYear(), d0.getMonth() + 1, 0).getDate();
      for (var blank = 0; blank < firstDow; blank++) {
        grid.appendChild(mk('div', 'fx-cal-day empty', ''));
      }
      for (var dayNum = 1; dayNum <= daysInMo; dayNum++) {
        var dayEl = mk('div', 'fx-cal-day' + (dayNum === d0.getDate() ? ' active' : ''), String(dayNum));
        if (dayNum === d0.getDate()) {
          dayEl.style.borderColor = v.accent || '#c63b3b';
          dayEl.style.color = v.accent || '#c63b3b';
        }
        grid.appendChild(dayEl);
      }
      page.appendChild(grid);
      var agoMo = yearsAgoMonth(d0);
      if (agoMo) {
        var ftr = mk('div', 'fx-cal-footer', agoMo);
        ftr.style.color = v.accent || '#c63b3b';
        page.appendChild(ftr);
      }
      calWrap.appendChild(page);
      sceneEl.appendChild(calWrap);
      kbTarget = page;
    } else if (mode === 'collage') {
      var cCount = Math.min(v.count || 3, Math.max(1, photos.length));
      var cPhotos = makeSafePhotos(photos, cCount);
      var cGrid = mk('div', 'fx-collage-grid fx-col-' + v.layout + ' photo-content-bounds');
      for (var ci = 0; ci < cCount; ci++) {
        var cCell = mk('div', 'fx-collage-cell cell-' + ci);
        cCell.appendChild(mkImg(cPhotos[ci].url, 'fx-cover-img'));
        cGrid.appendChild(cCell);
      }
      sceneEl.appendChild(cGrid);
      fullBleed = true;
      kbTarget = cGrid;
    } else if (mode === 'pip') {
      var pipPhotos = makeSafePhotos(photos, 2);
      var pipWrap = mk('div', 'fx-pip-wrap photo-content-bounds');
      pipWrap.appendChild(mkImg(pipPhotos[0].url, 'fx-cover-img'));
      // Avoid clock corner automatically
      var corner = v.corner || 'bl';
      if ((corner === 'tr' && clockPos === 'top-right') ||
          (corner === 'tl' && clockPos === 'top-left') ||
          (corner === 'br' && clockPos === 'bottom-right') ||
          (corner === 'bl' && clockPos === 'bottom-left')) {
        corner = (clockPos === 'top-right' || clockPos === 'bottom-right') ? 'bl' : 'br';
      }
      var inset = mk('div', 'fx-pip-inset corner-' + corner);
      inset.style.borderColor = v.border || '#ffffff';
      inset.appendChild(mkImg(pipPhotos[1].url, 'fx-cover-img'));
      pipWrap.appendChild(inset);
      sceneEl.appendChild(pipWrap);
      fullBleed = true;
      kbTarget = pipWrap;
    } else if (mode === 'thennow') {
      var tnPhotos = makeSafePhotos(photos, 2);
      var tnWrap = mk('div', 'fx-tn-wrap photo-content-bounds');
      tnWrap.style.background = v.bg || '#10141c';
      var tnA = mk('div', 'fx-tn-card');
      tnA.style.borderColor = v.frame || '#f2ece0';
      tnA.appendChild(mkImg(tnPhotos[0].url, 'fx-cover-img'));
      tnA.appendChild(mk('div', 'fx-tn-wash'));
      tnA.appendChild(mk('div', 'fx-tn-badge', 'THEN'));
      var tnd0 = parsePhotoDate(tnPhotos[0].name);
      if (tnd0) tnA.appendChild(mk('div', 'fx-tn-year', String(tnd0.getFullYear())));
      var tnB = mk('div', 'fx-tn-card');
      tnB.style.borderColor = v.frame || '#f2ece0';
      tnB.appendChild(mkImg(tnPhotos[1].url, 'fx-cover-img'));
      tnB.appendChild(mk('div', 'fx-tn-badge', 'NOW'));
      var tnd1 = parsePhotoDate(tnPhotos[1].name);
      if (tnd1) tnB.appendChild(mk('div', 'fx-tn-year', String(tnd1.getFullYear())));
      tnWrap.appendChild(tnA);
      tnWrap.appendChild(tnB);
      sceneEl.appendChild(tnWrap);
      fullBleed = true;
      kbTarget = tnWrap;
    } else if (mode === 'postcard') {
      var pcWrap = mk('div', 'fx-center-wrap');
      var pc = mk('div', 'fx-postcard photo-content-bounds');
      var pcLeft = mk('div', 'fx-pc-left');
      pcLeft.appendChild(mkImg(p0.url, 'fx-cover-img'));
      pc.appendChild(pcLeft);
      var pcRight = mk('div', 'fx-pc-right');
      var stamp = mk('div', 'fx-pc-stamp', v.label || 'POST CARD');
      stamp.style.borderColor = v.stamp || '#c63b3b';
      stamp.style.color = v.stamp || '#c63b3b';
      pcRight.appendChild(stamp);
      pcRight.appendChild(mk('div', 'fx-pc-wave', '~~~  ' + (dateStr || 'POSTMARK') + '  ~~~'));
      pcRight.appendChild(mk('div', 'fx-pc-note', dateStr ? ('Saved ' + dateStr) : 'Wish you were here'));
      pcRight.appendChild(mk('div', 'fx-pc-lines'));
      pc.appendChild(pcRight);
      pcWrap.appendChild(pc);
      sceneEl.appendChild(pcWrap);
      kbTarget = pc;
      tiltDeg = (Math.random() * 4) - 2;
    } else if (mode === 'slide') {
      var slWrap = mk('div', 'fx-center-wrap');
      var slMount = mk('div', 'fx-slide-mount photo-content-bounds');
      slMount.style.background = v.mount || '#f5f1e6';
      var stripe = mk('div', 'fx-slide-stripe');
      stripe.style.background = v.stripe || '#d43f2b';
      slMount.appendChild(stripe);
      slMount.appendChild(mk('div', 'fx-slide-label', v.label || 'KODACHROME 64'));
      var slWin = mk('div', 'fx-slide-win');
      slWin.appendChild(mkImg(p0.url, 'fx-cover-img'));
      slMount.appendChild(slWin);
      slMount.appendChild(mk('div', 'fx-slide-date', dateStr || '35MM TRANSPARENCY'));
      slWrap.appendChild(slMount);
      sceneEl.appendChild(slWrap);
      kbTarget = slMount;
      tiltDeg = (Math.random() * 2.4) - 1.2;
    } else if (mode === 'vhs') {
      var vhs = mk('div', 'fx-vhs-wrap photo-content-bounds');
      vhs.appendChild(mkImg(p0.url, 'fx-cover-img'));
      vhs.appendChild(mk('div', 'fx-vhs-scanlines'));
      var hud = mk('div', 'fx-vhs-hud');
      hud.style.color = v.color || '#f4f4f4';
      hud.appendChild(mk('div', 'fx-vhs-tl', (v.modeText || 'PLAY') + '   ' + (v.speed || 'SP')));
      hud.appendChild(mk('div', 'fx-vhs-bl', (MONTHS_SHORT[d0.getMonth()].toUpperCase() + ' ' + pad2(d0.getDate()) + ' ' + d0.getFullYear())));
      vhs.appendChild(hud);
      sceneEl.appendChild(vhs);
      fullBleed = true;
      kbTarget = vhs;
    } else if (mode === 'contact') {
      var ctPhotos = makeSafePhotos(photos, 4);
      var ctWrap = mk('div', 'fx-center-wrap');
      var sheet = mk('div', 'fx-contact-sheet photo-content-bounds');
      sheet.appendChild(mk('div', 'fx-contact-hdr', (v.stock || 'CONTACT SHEET') + '  \u00b7  ' + (formatMonthYearShort(d0) || 'ARCHIVE')));
      var ctGrid = mk('div', 'fx-contact-grid');
      for (var cti = 0; cti < 4; cti++) {
        var ctCell = mk('div', 'fx-contact-cell' + (cti === 0 ? ' hero' : ''));
        if (cti === 0) ctCell.style.borderColor = v.mark || '#e53e3e';
        ctCell.appendChild(mkImg(ctPhotos[cti].url, 'fx-cover-img'));
        ctCell.appendChild(mk('div', 'fx-contact-num', (cti + 1) + 'A'));
        ctGrid.appendChild(ctCell);
      }
      sheet.appendChild(ctGrid);
      ctWrap.appendChild(sheet);
      sceneEl.appendChild(ctWrap);
      kbTarget = sheet;
    } else if (mode === 'newsprint') {
      var npWrap = mk('div', 'fx-center-wrap');
      var np = mk('div', 'fx-newsprint photo-content-bounds');
      np.style.background = v.paper || '#ece6d6';
      np.appendChild(mk('div', 'fx-np-masthead', v.title || 'THE DAILY CHRONICLE'));
      np.appendChild(mk('div', 'fx-np-dateline', (DAYS_LONG[d0.getDay()] + ', ' + formatDateLong(d0)).toUpperCase()));
      var npImgBox = mk('div', 'fx-np-photo');
      npImgBox.appendChild(mkImg(p0.url, 'fx-cover-img'));
      np.appendChild(npImgBox);
      np.appendChild(mk('div', 'fx-np-caption', (seasonName(d0) + ' Archive Photo').toUpperCase()));
      npWrap.appendChild(np);
      sceneEl.appendChild(npWrap);
      kbTarget = np;
    } else if (mode === 'glass') {
      var glWrap = mk('div', 'fx-center-wrap');
      var gl = mk('div', 'fx-glass-box photo-content-bounds');
      gl.style.borderColor = v.rim || 'rgba(255,255,255,0.45)';
      var glImg = mkImg(p0.url, 'fx-photo-img');
      gl.appendChild(glImg);
      var pinPositions = ['tl', 'tr', 'bl', 'br'];
      for (var ppi = 0; ppi < pinPositions.length; ppi++) {
        var gp = mk('span', 'fx-glass-pin ' + pinPositions[ppi]);
        gp.style.background = v.pin || '#d4af37';
        gl.appendChild(gp);
      }
      gl.appendChild(mk('div', 'fx-glass-sheen'));
      glWrap.appendChild(gl);
      sceneEl.appendChild(glWrap);
      kbTarget = gl;
    } else if (mode === 'marquee') {
      var mqWrap = mk('div', 'fx-center-wrap');
      var mq = mk('div', 'fx-marquee-frame photo-content-bounds');
      mq.style.borderColor = v.trim || '#d4af37';
      mq.style.background = v.inner || '#181410';
      var mqInner = mk('div', 'fx-marquee-inner');
      mqInner.style.borderColor = v.trim || '#d4af37';
      mqInner.appendChild(mkImg(p0.url, 'fx-photo-img'));
      mq.appendChild(mqInner);
      if (dateStr) {
        var mqCap = mk('div', 'fx-marquee-cap', dateStr.toUpperCase());
        mqCap.style.color = v.trim || '#d4af37';
        mq.appendChild(mqCap);
      }
      mqWrap.appendChild(mq);
      sceneEl.appendChild(mqWrap);
      kbTarget = mq;
    } else if (mode === 'cyanotype') {
      var cyWrap = mk('div', 'fx-center-wrap');
      var cy = mk('div', 'fx-cyanotype photo-content-bounds');
      cy.style.background = v.bg || '#102a52';
      cy.style.borderColor = v.ink || '#cfe6ff';
      cy.style.color = v.ink || '#cfe6ff';
      var cyWin = mk('div', 'fx-cyan-win');
      cyWin.appendChild(mkImg(p0.url, 'fx-photo-img'));
      cyWin.appendChild(mk('div', 'fx-cyan-wash'));
      cy.appendChild(cyWin);
      cy.appendChild(mk('div', 'fx-cyan-meta', 'SPEC ' + pad2(d0.getMonth() + 1) + '-' + pad2(d0.getDate()) + '-' + d0.getFullYear() + '   //   FREEMEO ARCHIVE'));
      cyWrap.appendChild(cy);
      sceneEl.appendChild(cyWrap);
      kbTarget = cy;
    } else if (mode === 'triptych') {
      var tpWrap = mk('div', 'fx-center-wrap');
      var tp = mk('div', 'fx-triptych photo-content-bounds');
      tp.style.gap = (v.gap || 12) + 'px';
      var panels = [0, 50, 100];
      for (var tpi = 0; tpi < 3; tpi++) {
        var tpCell = mk('div', 'fx-triptych-panel');
        tpCell.style.borderColor = v.accent || v.frame || '#111111';
        var tpImg = mkImg(p0.url, 'fx-cover-img');
        tpImg.style.objectPosition = panels[tpi] + '% 50%';
        tpCell.appendChild(tpImg);
        tp.appendChild(tpCell);
      }
      tpWrap.appendChild(tp);
      sceneEl.appendChild(tpWrap);
      kbTarget = tp;
    }

    return {
      fullBleed: fullBleed,
      kenBurnsTarget: kbTarget,
      tiltDeg: tiltDeg
    };
  }

  var api = {
    CATALOG_SIZE: CATALOG_SIZE,
    MODES: MODES,
    TRANSITIONS: TRANSITIONS,
    KEN_BURNS: KEN_BURNS,
    BG_DRIFTS: BG_DRIFTS,
    ATMOSPHERES: ATMOSPHERES,
    EFFECT_CATALOG: EFFECT_CATALOG,
    computeCoverCrop: computeCoverCrop,
    renderAmbientBg: renderAmbientBg,
    applyBgDrift: applyBgDrift,
    applyKenBurns: applyKenBurns,
    applyTransition: applyTransition,
    pickNextEffect: pickNextEffect,
    getEffectByMode: getEffectByMode,
    buildSceneDom: buildSceneDom,
    parsePhotoDate: parsePhotoDate,
    formatDateShort: formatDateShort,
    yearsAgoToday: yearsAgoToday,
    seasonName: seasonName
  };

  if (typeof module !== 'undefined' && module.exports) {
    module.exports = api;
  }
  if (root) {
    root.FreemeoPhotoFX = api;
  }
})(typeof window !== 'undefined' ? window : globalThis);
