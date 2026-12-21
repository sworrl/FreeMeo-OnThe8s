fn main() {
    if std::env::var("CARGO_CFG_TARGET_OS").as_deref() == Ok("windows") {
        #[cfg(target_os = "windows")]
        {
            let mut res = winresource::WindowsResource::new();
            res.set_icon("assets/icon.ico");
            res.set("ProductName", "FreeMeo: OnThe8s Desktop");
            res.set(
                "FileDescription",
                "FreeMeo: OnThe8s Live Frame Viewer and Controller",
            );
            res.set("CompanyName", "Falcon Technix");
            res.set("LegalCopyright", "Falcon Technix");
            res.set("OriginalFilename", "freemeo-desktop.exe");
            res.set("InternalName", "freemeo-desktop");
            if let Err(e) = res.compile() {
                println!("cargo:warning=winresource compile skipped: {e}");
            }
        }
    }
    println!("cargo:rerun-if-changed=assets/icon.ico");
    println!("cargo:rerun-if-changed=assets/icon.png");
}
