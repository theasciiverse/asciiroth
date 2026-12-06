//! The game wrote its texts in HTML (messages, help, the scenarios' win and
//! lose pages); this turns them into lines for the terminal.

use crate::symbol::decode;

/// HTML to plain text: paragraphs and headings become blank-line separated
/// blocks, <br> a line break, list items get a bullet, tags go, entities are
/// decoded and runs of spaces collapse.
pub fn to_text(html: &str) -> String {
    let body = match (html.find("<body"), html.rfind("</body>")) {
        (Some(a), Some(b)) => {
            let a = a + html[a..].find('>').map(|i| i + 1).unwrap_or(0);
            &html[a..b]
        }
        _ => html,
    };
    let mut out = String::new();
    let mut i = 0;
    let bytes = body.as_bytes();
    let mut pre = false;
    while i < body.len() {
        if bytes[i] == b'<' {
            let end = body[i..].find('>').map(|j| i + j + 1).unwrap_or(body.len());
            let tag = body[i + 1..end - 1].trim().to_lowercase();
            let name: String = tag.trim_start_matches('/').chars().take_while(|c| c.is_alphanumeric()).collect();
            let closing = tag.starts_with('/');
            match name.as_str() {
                "br" => out.push('\n'),
                "p" | "div" | "h1" | "h2" | "h3" | "h4" | "table" | "ul" | "ol" | "dl" | "blockquote" => {
                    out.push_str("\n\n")
                }
                "tr" | "dt" | "dd" => out.push('\n'),
                "li" if !closing => out.push_str("\n- "),
                "td" | "th" if !closing => out.push(' '),
                "pre" => {
                    pre = !closing;
                    out.push('\n');
                }
                "title" | "style" | "script" if !closing => {
                    // skip the element's text
                    let close = format!("</{name}");
                    if let Some(j) = body[end..].to_lowercase().find(&close) {
                        let k = end + j;
                        i = k + body[k..].find('>').map(|x| x + 1).unwrap_or(0);
                        continue;
                    }
                }
                _ => {}
            }
            i = end;
        } else {
            let next = body[i..].find('<').map(|j| i + j).unwrap_or(body.len());
            let text = &body[i..next];
            if pre {
                out.push_str(&decode(text));
            } else {
                let t: String = text.split_whitespace().collect::<Vec<_>>().join(" ");
                let lead = text.starts_with(char::is_whitespace) && !out.ends_with([' ', '\n']) && !out.is_empty();
                let trail = text.ends_with(char::is_whitespace) && !t.is_empty();
                if lead {
                    out.push(' ');
                }
                out.push_str(&decode(&t));
                if trail {
                    out.push(' ');
                }
            }
            i = next;
        }
    }
    // tidy: trim each line, at most one blank line in a row
    let mut lines: Vec<String> = Vec::new();
    for l in out.lines() {
        let l = l.trim_end().to_string();
        let l = if pre_like(&l) { l } else { l.trim_start().to_string() };
        if l.is_empty() && lines.last().map(|x| x.is_empty()).unwrap_or(true) {
            continue;
        }
        lines.push(l);
    }
    while lines.last().map(|l| l.is_empty()).unwrap_or(false) {
        lines.pop();
    }
    lines.join("\n")
}

fn pre_like(l: &str) -> bool {
    l.starts_with("  ") && l.contains(['|', '\\', '/'])
}

/// Word-wraps text to a width.
pub fn wrap(text: &str, width: usize) -> Vec<String> {
    let mut out = Vec::new();
    for para in text.split('\n') {
        if para.trim().is_empty() {
            out.push(String::new());
            continue;
        }
        if para.starts_with("  ") && para.chars().count() <= width {
            out.push(para.to_string());
            continue;
        }
        let mut line = String::new();
        for word in para.split(' ').filter(|w| !w.is_empty()) {
            let wl = vis_len(word);
            let ll = vis_len(&line);
            if ll > 0 && ll + 1 + wl > width {
                out.push(std::mem::take(&mut line));
            }
            if !line.is_empty() {
                line.push(' ');
            }
            line.push_str(word);
        }
        out.push(line);
    }
    out
}

/// Visible length, counting an inline symbol (\u{1}rrggbbX\u{2}) as one.
pub fn vis_len(s: &str) -> usize {
    let mut n = 0;
    let mut chars = s.chars();
    while let Some(c) = chars.next() {
        if c == '\u{1}' {
            for _ in 0..6 {
                chars.next();
            }
            // the symbol itself
            if chars.next().is_some() {
                n += 1;
            }
            for c2 in chars.by_ref() {
                if c2 == '\u{2}' {
                    break;
                }
            }
        } else {
            n += 1;
        }
    }
    n
}

/// A message's lines (they may hold <br/> and entities), wrapped.
pub fn wrap_msg(msgs: &[String], width: i32) -> Vec<String> {
    let mut out = Vec::new();
    for m in msgs {
        let t = m.replace("<br/>", "\n").replace("<br>", "\n");
        let t = strip_tags(&t);
        out.extend(wrap(&decode(&t), width.max(8) as usize));
    }
    out
}

fn strip_tags(s: &str) -> String {
    let mut out = String::new();
    let mut in_tag = false;
    for c in s.chars() {
        match c {
            '<' => in_tag = true,
            '>' if in_tag => in_tag = false,
            _ if !in_tag => out.push(c),
            _ => {}
        }
    }
    out
}

#[cfg(test)]
mod tests {
    use super::*;
    #[test]
    fn html() {
        let t = to_text("<html><head><title>x</title></head><body><p>Hello &amp; <em>bye</em></p><p>Two<br/>lines</p></body></html>");
        assert_eq!(t, "Hello & bye\n\nTwo\nlines");
    }
    #[test]
    fn wraps() {
        assert_eq!(wrap("one two three", 7), vec!["one two", "three"]);
    }
}
