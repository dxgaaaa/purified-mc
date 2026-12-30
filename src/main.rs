use crossterm::{cursor, event::{self, Event, KeyCode, KeyEventKind, KeyModifiers}, execute, terminal::{self, ClearType}};
use std::{collections::{BTreeMap, VecDeque}, env, fs, io::{self, Write}, path::{Path, PathBuf}, time::{Duration, SystemTime}};

#[derive(Clone)]
struct Module { index: usize, enabled: bool, category: String, name: String, description: String }
fn home() -> PathBuf { PathBuf::from(env::var_os("HOME").or_else(|| env::var_os("USERPROFILE")).unwrap_or_default()).join(".purified-mc") }
fn modules(dir: &Path) -> Vec<Module> {
    fs::read_to_string(dir.join("modules.tsv")).unwrap_or_default().lines().filter_map(|line| {
        let mut f=line.splitn(5,'\t');
        Some(Module { index:f.next()?.parse().ok()?, enabled:f.next()?=="on", category:f.next()?.into(), name:f.next()?.into(), description:f.next()?.into() })
    }).collect()
}
fn online(dir:&Path)->bool {
    fs::metadata(dir.join("modules.tsv")).and_then(|m|m.modified()).ok()
      .and_then(|t|SystemTime::now().duration_since(t).ok()).is_some_and(|d|d<Duration::from_secs(5))
}
fn send(dir:&Path, cmd:&str)->io::Result<()> {
    let tmp=dir.join("tui-command.tmp");
    fs::write(&tmp,cmd)?;
    fs::rename(tmp,dir.join("command"))
}
fn safe(s:&str)->bool { !s.is_empty() && s.chars().all(|c|c.is_ascii_alphanumeric() || c=='-' || c=='_') }
fn profile(dir:&Path,name:&str)->PathBuf { dir.join(format!("profile-{name}.txt")) }
fn binds(dir:&Path)->BTreeMap<char,usize> {
    fs::read_to_string(dir.join("keybinds.txt")).unwrap_or_default().lines().filter_map(|l|{
        let (k,n)=l.split_once(' ')?; Some((k.chars().next()?,n.parse().ok()?))
    }).collect()
}
fn save_binds(dir:&Path,b:&BTreeMap<char,usize>)->io::Result<()> {
    fs::write(dir.join("keybinds.txt"),b.iter().map(|(k,v)|format!("{k} {v}\n")).collect::<String>())
}
fn main()->io::Result<()> {
    let mut version=env::args().nth(1).unwrap_or_else(||"1.21.4".into());
    if version!="1.21.4" && version!="26.3" { eprintln!("usage: purified-mc [1.21.4|26.3]"); return Ok(()); }
    terminal::enable_raw_mode()?;
    let mut out=io::stdout();
    execute!(out,terminal::EnterAlternateScreen,cursor::Hide)?;
    let result=run(&mut out,&mut version);
    let _=execute!(out,cursor::Show,terminal::LeaveAlternateScreen);
    let _=terminal::disable_raw_mode();
    result
}
fn run(out:&mut io::Stdout,version:&mut String)->io::Result<()> {
    let mut selected=0usize;
    let mut filter=String::new();
    let mut input:Option<String>=None;
    let mut notice=String::new();
    let mut queue:VecDeque<String>=VecDeque::new();
    let mut keys=binds(&home().join(&*version));
    loop {
        let dir=home().join(&*version);
        let live=online(&dir);
        if live && !dir.join("command").exists() {
            if let Some(cmd)=queue.pop_front() { if let Err(e)=send(&dir,&cmd){notice=e.to_string();} }
        }
        let all=modules(&dir);
        let list:Vec<_>=all.iter().filter(|m|format!("{} {} {}",m.name,m.category,m.description).to_lowercase().contains(&filter.to_lowercase())).collect();
        selected=selected.min(list.len().saturating_sub(1));
        let (_,height)=terminal::size().unwrap_or((80,24));
        let rows=(height as usize).saturating_sub(8).max(1);
        let start=selected.saturating_sub(rows-1);
        execute!(out,cursor::MoveTo(0,0),terminal::Clear(ClearType::All))?;
        write!(out,"purified-mc  /  control center\r\n{}  |  {}  |  {} modules\r\n",version,if live{"connected"}else{"offline"},all.len())?;
        write!(out,"filter: {}\r\n\r\n",filter)?;
        if !live { write!(out,"start minecraft with the matching bridge mod.\r\n")?; }
        else {
            for (i,m) in list.iter().enumerate().skip(start).take(rows) {
                let mark=if i==selected {">"}else{" "};
                let line=format!("{mark} {:>2} [{}] {:<18} {}",m.index+1,if m.enabled{"on "}else{"off"},m.name,m.category);
                write!(out,"{}\r\n",line)?;
            }
        }
        write!(out,"\r\nup/down: select | enter: toggle | /: search | : commands | q: quit\r\n")?;
        if let Some(m)=list.get(selected) { write!(out,"{}\r\n",m.description)?; }
        write!(out,"{}\r\n",notice)?;
        if let Some(s)=&input { write!(out,":{s}")?; }
        out.flush()?;
        if !event::poll(Duration::from_millis(250))? { continue; }
        let Event::Key(k)=event::read()? else {continue};
        if k.kind==KeyEventKind::Release {continue;}
        if let Some(buf)=input.as_mut() {
            match k.code {
                KeyCode::Esc=>input=None,
                KeyCode::Backspace=>{buf.pop();},
                KeyCode::Char(c)=>buf.push(c),
                KeyCode::Enter=>{
                    let cmd=input.take().unwrap_or_default();
                    let parts:Vec<&str>=cmd.split_whitespace().collect();
                    match parts.as_slice() {
                        ["search",rest @ ..]=>{filter=rest.join(" ");selected=0;},
                        ["version",v] if *v=="1.21.4" || *v=="26.3"=>{
                            *version=(*v).into(); keys=binds(&home().join(&*version)); queue.clear(); filter.clear();selected=0;
                        },
                        ["esp",v] if live && (*v=="on" || *v=="off")=>queue.push_back(format!("esp {v}")),
                        ["save",name] if live && safe(name)=>{let data=all.iter().filter(|m|m.enabled).map(|m|m.index.to_string()).collect::<Vec<_>>().join("\n"); notice=match fs::write(profile(&dir,name),data){Ok(())=>"profile saved".into(),Err(e)=>e.to_string()};},
                        ["load",name] if live && safe(name)=>match fs::read_to_string(profile(&dir,name)) {
                            Ok(s)=>{let ids:Vec<usize>=s.lines().filter_map(|l|l.parse().ok()).collect();
                                for m in &all {let want=ids.contains(&m.index);if want!=m.enabled{queue.push_back(format!("{} {}",m.index,if want{"on"}else{"off"}));}} notice="profile queued".into();},
                            Err(e)=>notice=e.to_string()
                        },
                        ["bind",key,num] if key.chars().count()==1=>if let Ok(n)=num.parse::<usize>() {if n>0 && all.iter().any(|m|m.index+1==n) {keys.insert(key.chars().next().unwrap(),n-1); let _=save_binds(&dir,&keys);notice="bind saved".into();}},
                        ["unbind",key]=>{if let Some(c)=key.chars().next(){keys.remove(&c);let _=save_binds(&dir,&keys);}},
                        ["help"]=>notice="esp on/off | save NAME | load NAME | bind KEY NUMBER | unbind KEY | version VERSION | search TEXT".into(),
                        _=>notice="unknown command; type :help".into(),
                    }
                },
                _=>{}
            }
            continue;
        }
        match k.code {
            KeyCode::Char('q') | KeyCode::Esc=>break,
            KeyCode::Char('c') if k.modifiers.contains(KeyModifiers::CONTROL)=>break,
            KeyCode::Up=>selected=selected.saturating_sub(1),
            KeyCode::Down=>selected=(selected+1).min(list.len().saturating_sub(1)),
            KeyCode::Char('/')=>input=Some("search ".into()),
            KeyCode::Char(':')=>input=Some(String::new()),
            KeyCode::Enter if live=>if let Some(m)=list.get(selected){queue.push_back(format!("{} {}",m.index,if m.enabled{"off"}else{"on"}));},
            KeyCode::Char(c) if live=>if let Some(i)=keys.get(&c){if let Some(m)=all.iter().find(|m|m.index==*i){queue.push_back(format!("{} {}",m.index,if m.enabled{"off"}else{"on"}));}},
            _=>{}
        }
    }
    Ok(())
}
