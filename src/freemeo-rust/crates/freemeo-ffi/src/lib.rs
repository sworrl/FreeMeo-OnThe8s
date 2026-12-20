use std::ffi::{CStr, CString};
use std::os::raw::{c_char, c_int};
use std::path::PathBuf;
use std::sync::{Mutex, OnceLock};

use freemeo_server::{AppState, ServerConfig};
use tokio::runtime::Runtime;
use tokio::sync::watch;

struct RunningHandle {
    runtime: Runtime,
    shutdown_tx: watch::Sender<bool>,
}

static ENGINE: OnceLock<Mutex<Option<RunningHandle>>> = OnceLock::new();
static VERSION_CSTR: OnceLock<CString> = OnceLock::new();

fn engine_slot() -> &'static Mutex<Option<RunningHandle>> {
    ENGINE.get_or_init(|| Mutex::new(None))
}

unsafe fn cstr_to_string(ptr: *const c_char, fallback: &str) -> String {
    if ptr.is_null() {
        return fallback.to_string();
    }
    CStr::from_ptr(ptr)
        .to_str()
        .map(|s| s.to_string())
        .unwrap_or_else(|_| fallback.to_string())
}

/// Start the embedded FreeMeo API + Display servers in a background Tokio runtime.
/// Returns 0 on success, 1 if already running, negative on error.
///
/// # Safety
/// Every non-null string pointer must point to a valid NUL-terminated UTF-8 C string
/// for the duration of this call.
#[no_mangle]
pub unsafe extern "C" fn freemeo_start(
    assets_dir: *const c_char,
    data_dir: *const c_char,
    photos_dir: *const c_char,
    bind: *const c_char,
    api_port: u16,
    display_port: u16,
) -> c_int {
    let Ok(mut guard) = engine_slot().lock() else {
        return -1;
    };
    if guard.is_some() {
        return 1;
    }

    let assets = PathBuf::from(cstr_to_string(assets_dir, "assets"));
    let data = PathBuf::from(cstr_to_string(data_dir, "data"));
    let photos = PathBuf::from(cstr_to_string(photos_dir, "photos"));
    let bind_addr = cstr_to_string(bind, "127.0.0.1");

    let cfg = ServerConfig {
        assets_dir: assets,
        data_dir: data,
        photos_dir: photos,
        device_seed: format!("{}-{}", std::env::consts::OS, std::env::consts::ARCH),
        api_port,
        display_port,
    };

    let state = match AppState::init(cfg) {
        Ok(s) => s,
        Err(_) => return -2,
    };

    let runtime = match tokio::runtime::Builder::new_multi_thread()
        .worker_threads(2)
        .max_blocking_threads(4)
        .enable_all()
        .build()
    {
        Ok(rt) => rt,
        Err(_) => return -3,
    };

    let (shutdown_tx, shutdown_rx) = watch::channel(false);
    runtime.spawn(async move {
        let _ = freemeo_server::run_servers(state, &bind_addr, api_port, display_port, shutdown_rx).await;
    });

    *guard = Some(RunningHandle {
        runtime,
        shutdown_tx,
    });
    0
}

/// Gracefully stop the embedded servers and tear down the Tokio runtime.
#[no_mangle]
pub extern "C" fn freemeo_stop() -> c_int {
    let Ok(mut guard) = engine_slot().lock() else {
        return -1;
    };
    if let Some(handle) = guard.take() {
        let _ = handle.shutdown_tx.send(true);
        handle.runtime.shutdown_background();
        return 0;
    }
    1
}

/// Return static NUL-terminated version string.
#[no_mangle]
pub extern "C" fn freemeo_version() -> *const c_char {
    VERSION_CSTR
        .get_or_init(|| {
            CString::new(freemeo_core::VERSION).unwrap_or_else(|_| CString::default())
        })
        .as_ptr()
}

// Android JNI bridge for com.weatherstartv.RustCore (zero external jni crate dependency).
#[cfg(target_os = "android")]
mod android_jni {
    use super::*;
    use std::ffi::c_void;

    #[repr(C)]
    pub struct JniNativeInterface {
        reserved: [*const c_void; 167],
        new_string_utf: unsafe extern "C" fn(*mut *const JniNativeInterface, *const c_char) -> *mut c_void,
        reserved2: [*const c_void; 1],
        get_string_utf_chars:
            unsafe extern "C" fn(*mut *const JniNativeInterface, *mut c_void, *mut u8) -> *const c_char,
        release_string_utf_chars:
            unsafe extern "C" fn(*mut *const JniNativeInterface, *mut c_void, *const c_char),
    }

    pub type JniEnv = *mut *const JniNativeInterface;

    unsafe fn jstring_to_cstring(env: JniEnv, jstr: *mut c_void) -> Option<CString> {
        if jstr.is_null() {
            return None;
        }
        let get = (**env).get_string_utf_chars;
        let rel = (**env).release_string_utf_chars;
        let raw = get(env, jstr, std::ptr::null_mut());
        if raw.is_null() {
            return None;
        }
        let owned = CStr::from_ptr(raw).to_owned();
        rel(env, jstr, raw);
        Some(owned)
    }

    #[no_mangle]
    pub unsafe extern "C" fn Java_com_weatherstartv_RustCore_nativeStart(
        env: JniEnv,
        _class: *mut c_void,
        assets_dir: *mut c_void,
        data_dir: *mut c_void,
        photos_dir: *mut c_void,
        bind: *mut c_void,
        api_port: i32,
        display_port: i32,
    ) -> i32 {
        let a = jstring_to_cstring(env, assets_dir);
        let d = jstring_to_cstring(env, data_dir);
        let p = jstring_to_cstring(env, photos_dir);
        let b = jstring_to_cstring(env, bind);
        freemeo_start(
            a.as_ref().map(|s| s.as_ptr()).unwrap_or(std::ptr::null()),
            d.as_ref().map(|s| s.as_ptr()).unwrap_or(std::ptr::null()),
            p.as_ref().map(|s| s.as_ptr()).unwrap_or(std::ptr::null()),
            b.as_ref().map(|s| s.as_ptr()).unwrap_or(std::ptr::null()),
            api_port.clamp(1, 65535) as u16,
            display_port.clamp(1, 65535) as u16,
        )
    }

    #[no_mangle]
    pub extern "C" fn Java_com_weatherstartv_RustCore_nativeStop(
        _env: JniEnv,
        _class: *mut c_void,
    ) -> i32 {
        freemeo_stop()
    }

    #[no_mangle]
    pub unsafe extern "C" fn Java_com_weatherstartv_RustCore_nativeVersion(
        env: JniEnv,
        _class: *mut c_void,
    ) -> *mut c_void {
        if env.is_null() || (*env).is_null() {
            return std::ptr::null_mut();
        }
        let new_utf = (**env).new_string_utf;
        new_utf(env, freemeo_version())
    }
}
