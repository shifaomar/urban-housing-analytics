import React, { useEffect, useState } from 'react';
import { getAllNotes, getNotesSortedByDueDateAsc, getNotesSortedByDueDateDesc, 
  getNotesSortedByProgressAsc, getNotesSortedByProgressDesc, updateNoteProgress } from '../services/noteService';
import { Note } from '../types/Note';

interface NoteListProps {
  filter: string; // Prop for filtering tasks
}

const NoteList: React.FC<NoteListProps> = ({ filter }) => {
  const [notes, setNotes] = useState<Note[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [sortBy, setSortBy] = useState<string>('default');

  useEffect(() => {
    fetchNotes();
  }, [sortBy]);

  const fetchNotes = async () => {
    setLoading(true);
    try {
      let fetchedNotes: Note[] = [];
      if (sortBy === 'dueDateAsc') fetchedNotes = await getNotesSortedByDueDateAsc();
      else if (sortBy === 'dueDateDesc') fetchedNotes = await getNotesSortedByDueDateDesc();
      else if (sortBy === 'progressAsc') fetchedNotes = await getNotesSortedByProgressAsc();
      else if (sortBy === 'progressDesc') fetchedNotes = await getNotesSortedByProgressDesc();
      else fetchedNotes = await getAllNotes();

      setNotes(fetchedNotes);
    } catch (err) {
      console.error('Error fetching notes:', err);
      setError('Failed to fetch notes');
    } finally {
      setLoading(false);
    }
  };

  const handleProgressUpdate = async (id: number, progress: string) => {
    try {
      await updateNoteProgress(id, progress);
      const updatedNotes = notes.map((note) =>
        note.id === id ? { ...note, progress } : note
      );
      setNotes(updatedNotes);
    } catch (err) {
      console.error('Error updating progress:', err);
      setError('Failed to update progress');
    }
  };

  // Filter notes based on the selected filter
  const filteredNotes =
    filter === 'all' ? notes : notes.filter((note) => note.progress === filter);

  if (loading) return <p>Loading...</p>;
  if (error) return <p>{error}</p>;

  return (
    <div>
      <h2>All Notes</h2>

       {/* Sorting Dropdown */}
       <div style={{ marginBottom: '1em' }}>
        <label>Sort by: </label>
        <select value={sortBy} onChange={(e) => setSortBy(e.target.value)}>
          <option value="default">Default</option>
          <option value="dueDateAsc">Due Date (Earliest First)</option>
          <option value="dueDateDesc">Due Date (Latest First)</option>
          <option value="progressAsc">Progress (Ascending)</option>
          <option value="progressDesc">Progress (Descending)</option>
        </select>
      </div>


      <ul>
        {filteredNotes.map(note => (
          <li key={note.id}>
            <p><strong>Text:</strong> {note.text}</p>
            <p><strong>Progress:</strong> {note.progress}</p>
            <p><strong>Due Date:</strong> {note.dueDate ? note.dueDate : "No due date set"}</p>
            <div>
              <button onClick={() => handleProgressUpdate(note.id, 'not started')}>Not Started</button>
              <button onClick={() => handleProgressUpdate(note.id, 'in progress')}>In Progress</button>
              <button onClick={() => handleProgressUpdate(note.id, 'done')}>Done</button>
            </div>
          </li>
        ))}
        {filteredNotes.length === 0 && (
          <p style={{ textAlign: "center" }}>No tasks match the selected filter.</p>
        )}
      </ul>
    </div>
  );
};

export default NoteList;
