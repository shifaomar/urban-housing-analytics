// package com.example.cis4900.spring.template.controllers;

// import static org.junit.jupiter.api.Assertions.assertEquals;
// import static org.junit.jupiter.api.Assertions.assertNotNull;
// import static org.mockito.Mockito.times;
// import static org.mockito.Mockito.verify;
// import static org.mockito.Mockito.when;

// import java.util.ArrayList;
// import java.util.List;


// import org.junit.jupiter.api.Test;
// import org.mockito.InjectMocks;
// import org.mockito.Mock;
// import org.junit.jupiter.api.extension.ExtendWith;
// import org.mockito.junit.jupiter.MockitoExtension;  // works with JUnit 5 

// import com.example.cis4900.spring.template.trends.HousingProjectSevice;
// import com.example.cis4900.spring.template.trends.models.HousingProject;


// /*
//  * This file will look very similar to NotesServiceImplTest.java however that file tests NotesDao and NotesServiceImpl's inteactions
//  * while this file tests NotesServices and NotesController interactions 
//  */
// @ExtendWith(MockitoExtension.class)  //Inits all @Mocks and @InjectMocks before each @Test, a more modern approach to @BeforeEach
// public class NotesControllerTest 
// {

//     @Mock
//     private HousingProjectSevice notesService;  //extendwith will initalize this before each @Test

//     @InjectMocks 
//     private HousingTrendsController notesController;   //extendwith will initalize this before each @Test

//     @Test
//     public void testAddNote() {
//         HousingProject newNote = new HousingProject();
//         when(notesService.addNote(newNote)).thenReturn("Saved");

//         String result = notesService.addNote(newNote);

//         assertEquals("Saved", result);
//         verify(notesService, times(1)).addNote(newNote);
//     }

//     // come back to this file and the rest of the tests after email reply 
//     @Test
//     public void testGetaNote() {
//         HousingProject newNote = new HousingProject();
//         newNote.setId(1);
//         newNote.setText("Test newNote");
//         newNote.setProgress("newNote in Progress");

//         when(notesService.getNote(1)).thenReturn(newNote);

//         HousingProject result = notesController.getNote(1);
        
//         assertNotNull(result);
//         assertEquals(newNote, result);
//         verify(notesService, times(1)).getNote(1);
//         // Note response = notesController.getNote(1); 
//     }

//     @Test 
//     public void testUpdateNote() {
//         HousingProject updatedNote = new HousingProject();
//         updatedNote.setId(1);
//         updatedNote.setText("Updated Note Test");
//         updatedNote.setProgress("Completed");


//         when(notesService.updateNote(updatedNote)).thenReturn("Update");

//         String result = notesController.updateNote(updatedNote);

//         assertNotNull(result);
//         assertEquals("Update", result);

//         verify(notesService, times(1)).updateNote(updatedNote);
//     }

//     @Test
//     public void testDeleteNotes() {
//         Integer id = 1;

//         when(notesService.deleteNote(id)).thenReturn("Deleted");

//         String result = notesController.deleteNote(id);

//         assertEquals("Deleted", result);
//         verify(notesService, times(1)).deleteNote(id);
//     }


//     @Test 
//     public void testAllNotes() {
//         List<HousingProject> expectedNotes = new ArrayList<>();

//         HousingProject noteOne = new HousingProject();
//         noteOne.setId(1);
//         noteOne.setText("Note One");
//         noteOne.setProgress("In Progress");
//         expectedNotes.add(noteOne);

//         HousingProject noteTwo = new HousingProject();
//         noteTwo.setId(2);
//         noteTwo.setText("Note Two");
//         noteTwo.setProgress("Completed");

//         when(notesService.allNotes()).thenReturn(expectedNotes);

//         Iterable<HousingProject> result = notesController.allNotes();

//         assertNotNull(result);
//         assertEquals(expectedNotes, result);
//         verify(notesService, times(1)).allNotes();
//     }

//     @Test 
//     public void testCount() {
//         Integer expectedCount = 5;

//         when(notesService.count()).thenReturn(expectedCount);

//         Integer result = notesController.count();

//         assertNotNull(result);
//         assertEquals(expectedCount, result);
//         verify(notesService, times(1)).count();
//     }

//     @Test
//     public void testUpdatedProgress() {
//         String text = "Progress Changed";
//         String comNote = "Test note completed";
//         HousingProject note = new HousingProject();
//         note.setId(1);
//         note.setText("Test note");
//         note.setProgress("Test note in progress");

//         when(notesService.updateProgress(1, comNote)).thenReturn(text);
        
//         String result = notesController.updateProgress(1, comNote);

//         assertEquals(text, result);
//         verify(notesService, times(1)).updateProgress(1, comNote);
//     }

// }