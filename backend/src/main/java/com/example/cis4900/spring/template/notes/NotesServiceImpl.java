package com.example.cis4900.spring.template.notes;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.cis4900.spring.template.notes.dao.NotesDao;
import com.example.cis4900.spring.template.notes.models.Note;

import java.util.List;

@Service
public class NotesServiceImpl implements NotesService {
    @Autowired
    private NotesDao notesDao;

    @Override
    public String addNote(Note newNote) {
        try {
            notesDao.save(newNote);
        } catch (Exception exception) {
            return exception.getMessage();
        }
        return "Saved";
    }

    @Override
    public Note getNote(Integer id) {
        return notesDao.findById(id).get();
    }

    @Override
    public String updateNote(Note updatedNote) {
        try {
            notesDao.save(updatedNote);
        } catch (Exception exception) {
            return exception.getMessage();
        }
        return "Updated";
    }

    @Override
    public String deleteNote(Integer id) {
        try {
            notesDao.deleteById(id);
        } catch (Exception exception) {
            return exception.getMessage();
        }
        return "Deleted";
    }

    @Override
    public Iterable<Note> allNotes() {
        return notesDao.findAll();
    }

    @Override
    public Integer count() {
        return notesDao.getCount();
    }

    @Override
    public String updateProgress(Integer id, String progress){
        try{
            Note note = notesDao.findById(id).orElseThrow(() -> new RuntimeException("Note not found"));
            note.setProgress(progress);
            notesDao.save(note);
            return "Progress modified";
        } catch (Exception exception){
            return exception.getMessage();
        }
    }

    @Override
    public List<Note> getNotesSortedByDueDateAsc() {
        return notesDao.findAllByOrderByDueDateAsc();
    }

    @Override
    public List<Note> getNotesSortedByDueDateDesc() {
        return notesDao.findAllByOrderByDueDateDesc();
    }

    @Override
    public List<Note> getNotesSortedByProgressAsc() {
        return notesDao.findAllByOrderByProgressAsc();
    }

    @Override
    public List<Note> getNotesSortedByProgressDesc() {
        return notesDao.findAllByOrderByProgressDesc();
    }
}