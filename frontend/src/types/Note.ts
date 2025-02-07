export interface Note {
  id: number;
  text: string;
  progress: string;
  dueDate?: string; //optional(YYYY-MM-DD)
}
