import React, { useState } from 'react';
import { addNote } from '../services/noteService';

interface AddNoteProps {
  onNoteAdded: () => void;
}

const AddNote: React.FC<AddNoteProps> = ({ onNoteAdded }) => {
  const [text, setText] = useState('');
  const [dueDate, setDueDate] = useState<string>('');

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    await addNote({ text, progress: 'not started', dueDate });
    setText('');
    setDueDate('');
    onNoteAdded(); // Trigger the refresh
  };

  return (
    <form onSubmit={handleSubmit}>
      <div>
        <label>Text</label>
        <textarea value={text} onChange={(e) => setText(e.target.value)} />
      </div>
      <div>
        <label>Due Date</label>
        <input 
          type="date" 
          value={dueDate} 
          onChange={(e) => setDueDate(e.target.value)} 
        />
      </div>
      <button type="submit">Add Note</button>
    </form>
  );
};

export default AddNote;
