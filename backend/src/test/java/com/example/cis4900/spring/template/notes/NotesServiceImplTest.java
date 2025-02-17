// package com.example.cis4900.spring.template.notes;

// // import static org.junit.jupiter.api.Assertions.assertArrayEquals;
// import static org.junit.jupiter.api.Assertions.assertEquals;
// import static org.junit.jupiter.api.Assertions.assertNotNull;
// import static org.mockito.Mockito.*;

// // import java.lang.StackWalker.Option;
// import java.util.ArrayList;
// import java.util.List;
// import java.util.Optional;

// // import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.extension.ExtendWith;
// import org.mockito.InjectMocks;
// import org.mockito.Mock;
// // import org.mockito.MockitoAnnotations;
// import org.mockito.junit.jupiter.MockitoExtension;

// import com.example.cis4900.spring.template.trends.dao.HousingProjectDao;
// import com.example.cis4900.spring.template.trends.models.HousingProject;

// @ExtendWith(MockitoExtension.class)
// public class NotesServiceImplTest {

//     @Mock
//     private HousingProjectDao notesDao;

//     @InjectMocks
//     private HousingProjectSeviceImpl notesService;

//     // @BeforeEach
//     // public void setUp() {
//     //     MockitoAnnotations.initMocks(this);
//     // }

//     @Test
//     public void testAddNote() {
//         HousingProject newNote = new HousingProject();
//         when(notesDao.save(newNote)).thenReturn(newNote);

//         String result = notesService.addNote(newNote);

//         assertEquals("Saved", result);
//         verify(notesDao, times(1)).save(newNote);
//     }

//     @Test
//     public void testGetNote() {
//         HousingProject expectedNote = new HousingProject();
//         when(notesDao.findById(1)).thenReturn(Optional.of(expectedNote));

//         HousingProject result = notesService.getNote(1);

//         assertNotNull(result);
//         assertEquals(expectedNote, result);
//         verify(notesDao, times(1)).findById(1);
//     }

//     @Test
//     public void testUpdateNote() {
//         HousingProject updatedNote = new HousingProject();
//         when(notesDao.save(updatedNote)).thenReturn(updatedNote);

//         String result = notesService.updateNote(updatedNote);

//         assertEquals("Updated", result);
//         verify(notesDao, times(1)).save(updatedNote);
//     }

//     @Test
//     public void testDeleteNote() {
//         Integer id = 1;

//         String result = notesService.deleteNote(id);

//         assertEquals("Deleted", result);
//         verify(notesDao, times(1)).deleteById(id);
//     }

//     @Test
//     public void testAllNotes() {
//         List<HousingProject> expectedNotes = new ArrayList<>();
//         when(notesDao.findAll()).thenReturn(expectedNotes);

//         Iterable<HousingProject> result = notesService.allNotes();

//         assertNotNull(result);
//         assertEquals(expectedNotes, result);
//         verify(notesDao, times(1)).findAll();
//     }

//     @Test
//     public void testCount() {
//         Integer expectedCount = 5;
//         when(notesDao.getCount()).thenReturn(expectedCount);

//         Integer result = notesService.count();

//         assertNotNull(result);
//         assertEquals(expectedCount, result);
//         verify(notesDao, times(1)).getCount();
//     }

//     @Test 
//     public void testUpdateProgress() {
//         String comNote = "Test note completed";
        
//         // this sets up and populates the values of the note
//         HousingProject note = new HousingProject();
//         note.setId(1);
//         note.setText("Test note");
//         note.setProgress("Test note in progress");
//         when(notesDao.findById(1)).thenReturn(Optional.of(note));

//         String result = notesService.updateProgress(1, comNote);

//         assertEquals("Progress modified", result);
//         assertEquals(comNote, note.getProgress());
//         verify(notesDao, times(1)).findById(1);
//         verify(notesDao, times(1)).save(note);
//     }
// }
