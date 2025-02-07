package com.example.cis4900.spring.template.controllers;

import com.example.cis4900.spring.template.notes.NotesService;
import com.example.cis4900.spring.template.notes.models.Note;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/notes")
public class NotesController {
    private NotesService notesService;

    @Autowired
    NotesController(NotesService notesService) {
        this.notesService = notesService;
    }

    @PostMapping("/add")
    private @ResponseBody String addNote(@RequestBody Note newNote) {
        return notesService.addNote(newNote);
    }

    @GetMapping("/get/{id}")
    protected @ResponseBody Note getNote(@PathVariable Integer id) {
        return notesService.getNote(id);
    }

    @PutMapping("/update")
    protected @ResponseBody String updateNote(@RequestBody Note updatedNote) {
        return notesService.updateNote(updatedNote);
    }

    @DeleteMapping("/delete/{id}")
    protected @ResponseBody String deleteNote(@PathVariable Integer id) {
        return notesService.deleteNote(id);
    }

    @GetMapping("/all")
    protected @ResponseBody Iterable<Note> allNotes() {
        return notesService.allNotes();
    }

    @GetMapping("/count")
    protected @ResponseBody Integer count() {
        return notesService.count();
    }

    @PutMapping("/update-progress/{id}")
    protected @ResponseBody String updateProgress(@PathVariable Integer id, @RequestBody String progress){
        return notesService.updateProgress(id, progress);
    }

    @GetMapping("/sorted/due-date/asc")
    protected @ResponseBody List<Note> getNotesSortedByDueDateAsc() {
        return notesService.getNotesSortedByDueDateAsc();
    }

    @GetMapping("/sorted/due-date/desc")
    protected @ResponseBody List<Note> getNotesSortedByDueDateDesc() {
        return notesService.getNotesSortedByDueDateDesc();
    }

    @GetMapping("/sorted/progress/asc")
    protected @ResponseBody List<Note> getNotesSortedByProgressAsc() {
        return notesService.getNotesSortedByProgressAsc();
    }

    @GetMapping("/sorted/progress/desc")
    protected @ResponseBody List<Note> getNotesSortedByProgressDesc() {
        return notesService.getNotesSortedByProgressDesc();
    }
    
}
