import React, { useState, useEffect } from 'react';
import { getNoteCount } from '../services/noteService';

interface NoteCountProps {
  refreshKey: number;
}

const NoteCount: React.FC<NoteCountProps> = ({ refreshKey }) => {
  const [count, setCount] = useState<number | null>(null);

  useEffect(() => {
    const fetchNotesCount = async () => {
      setCount(await getNoteCount());
    };
    fetchNotesCount();
  }, [refreshKey]);

  return (
    <div>
      {count !== null ? (
        <p>Note Count = {count}</p>
      ) : (
        <p>Loading...</p>
      )}
    </div>
  );
};

export default NoteCount;
