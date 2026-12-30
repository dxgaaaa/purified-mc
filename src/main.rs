use std::{env, fs, io::{self, Write}, path::{Path, PathBuf}, time::{Duration, SystemTime}};

struct Module {
    index: usize,
    enabled: bool,
    category: String,
    name: String,
    description: String,
}

fn directory(version: &str) -> Option<PathBuf> {
    let home = env::var_os("HOME").or_else(|| env::var_os("USERPROFILE"))?;
    Some(PathBuf::from(home).join(".purified-mc").join(version))
}

fn modules(dir: &Path) -> Vec<Module> {
    fs::read_to_string(dir.join("modules.tsv")).unwrap_or_default().lines().filter_map(|line| {
        let mut fields = line.splitn(5, '\t');
        Some(Module {
            index: fields.next()?.parse().ok()?,
            enabled: fields.next()? == "on",
            category: fields.next()?.into(),
            name: fields.next()?.into(),
            description: fields.next()?.into(),
        })
    }).collect()
}

fn connected(dir: &Path) -> bool {
    fs::metadata(dir.join("modules.tsv")).and_then(|m| m.modified()).ok()
        .and_then(|t| SystemTime::now().duration_since(t).ok())
        .is_some_and(|age| age < Duration::from_secs(5))
}

fn send(dir: &Path, index: usize, enabled: bool) -> io::Result<()> {
    let command = dir.join("command");
    if command.exists() {
        return Err(io::Error::new(io::ErrorKind::WouldBlock, "previous command pending"));
    }
    let tmp = dir.join(format!("command-{}.tmp", std::process::id()));
    fs::write(&tmp, format!("{} {}", index, if enabled { "on" } else { "off" }))?;
    fs::rename(tmp, command)
}

fn main() {
    let mut version = env::args().nth(1).unwrap_or_else(|| "1.21.4".into());
    if version != "1.21.4" && version != "26.3" {
        eprintln!("usage: purified-mc [1.21.4|26.3]");
        return;
    }
    let mut filter = String::new();
    let mut notice = String::new();
    loop {
        let Some(dir) = directory(&version) else { eprintln!("home directory unavailable"); return; };
        let online = connected(&dir);
        let list = modules(&dir);
        print!("\x1b[2J\x1b[H");
        println!("  purified-mc / control center");
        println!("  version: {}    bridge: {}", version, if online { "connected" } else { "offline" });
        println!("  ----------------------------------------");
        if !online {
            println!("  start minecraft with the matching bridge mod.");
        } else {
            for m in list.iter().filter(|m| {
                let hay = format!("{} {} {}", m.name, m.category, m.description).to_lowercase();
                hay.contains(&filter.to_lowercase())
            }) {
                println!("  {:>2}  [{}] {:<20} {} / {}", m.index + 1,
                    if m.enabled { "on " } else { "off" }, m.name, m.category, m.description);
            }
        }
        println!("  ----------------------------------------");
        println!("  number: toggle | /text: search | /: clear");
        println!("  v 1.21.4 / v 26.3: version | r: refresh | q: quit");
        if !notice.is_empty() { println!("  {}", notice); notice.clear(); }
        print!("  > ");
        if io::stdout().flush().is_err() { break; }
        let mut line = String::new();
        if io::stdin().read_line(&mut line).unwrap_or(0) == 0 { break; }
        let cmd = line.trim();
        if cmd == "q" { break; }
        if cmd == "r" || cmd.is_empty() { continue; }
        if let Some(q) = cmd.strip_prefix('/') { filter = q.trim().into(); continue; }
        if let Some(v) = cmd.strip_prefix("v ") {
            if v == "1.21.4" || v == "26.3" { version = v.into(); filter.clear(); }
            else { notice = "unsupported version".into(); }
            continue;
        }
        if let Ok(n) = cmd.parse::<usize>() {
            if online {
                if let Some(m) = list.iter().find(|m| m.index + 1 == n) {
                    notice = match send(&dir, m.index, !m.enabled) {
                        Ok(()) => "command sent; refresh to see state".into(),
                        Err(e) => format!("bridge error: {e}"),
                    };
                    continue;
                }
            }
        }
        notice = "unknown command or bridge offline".into();
    }
}
