//! core/Bag.java: an ordered list of pieces with counts. Entries are found
//! by identity (the same Rc), as in the Java.

use std::rc::Rc;

pub struct Entry<T: ?Sized> {
    pub piece: Rc<T>,
    pub count: i32,
    pub ammo: i32,
}

impl<T: ?Sized> Clone for Entry<T> {
    fn clone(&self) -> Self {
        Entry { piece: self.piece.clone(), count: self.count, ammo: self.ammo }
    }
}

pub struct Bag<T: ?Sized> {
    pub entries: Vec<Entry<T>>,
}

impl<T: ?Sized> Clone for Bag<T> {
    fn clone(&self) -> Self {
        Bag { entries: self.entries.clone() }
    }
}

impl<T: ?Sized> Default for Bag<T> {
    fn default() -> Self {
        Bag { entries: Vec::new() }
    }
}

impl<T: ?Sized> Bag<T> {
    pub fn new() -> Self {
        Bag { entries: Vec::new() }
    }
    pub fn find(&self, p: &Rc<T>) -> Option<usize> {
        self.entries.iter().position(|e| Rc::ptr_eq(&e.piece, p))
    }
    pub fn add(&mut self, p: Rc<T>) {
        match self.find(&p) {
            Some(i) => self.entries[i].count += 1,
            None => self.entries.push(Entry { piece: p, count: 1, ammo: 0 }),
        }
    }
    pub fn add_at(&mut self, index: usize, p: Rc<T>) {
        match self.find(&p) {
            Some(i) => self.entries[i].count += 1,
            None => {
                let index = index.min(self.entries.len());
                self.entries.insert(index, Entry { piece: p, count: 1, ammo: 0 })
            }
        }
    }
    pub fn remove(&mut self, p: &Rc<T>) {
        if let Some(i) = self.find(p) {
            self.entries[i].count -= 1;
            if self.entries[i].count <= 0 {
                self.entries.remove(i);
            }
        }
    }
    pub fn count(&self, p: &Rc<T>) -> i32 {
        self.find(p).map(|i| self.entries[i].count).unwrap_or(0)
    }
    /// getIndex: -1 when absent
    pub fn index(&self, p: &Rc<T>) -> i32 {
        self.find(p).map(|i| i as i32).unwrap_or(-1)
    }
    pub fn last(&self) -> Option<Rc<T>> {
        self.entries.last().map(|e| e.piece.clone())
    }
    pub fn get(&self, index: i32) -> Option<Rc<T>> {
        if index < 0 {
            return None;
        }
        self.entries.get(index as usize).map(|e| e.piece.clone())
    }
    pub fn contains(&self, p: &Rc<T>) -> bool {
        self.find(p).is_some()
    }
    pub fn is_empty(&self) -> bool {
        self.entries.is_empty()
    }
    pub fn size(&self) -> usize {
        self.entries.len()
    }
}
