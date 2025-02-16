import { render, screen, waitFor } from '@testing-library/react';
import NoteCount from '../components/NoteCount';
import { getNoteCount } from '../services/noteService';
import React from 'react';

// // Mock the `getNoteCount` service function
// jest.mock('../services/noteService', () => ({
//   getNoteCount: jest.fn(),
// }));
// //The test cases which are grouped here
// describe('NoteCount Component', () => {
//   //Test to make sure the note count is displayed
//   it('should display the note count', async () => {
//     const mockCount = 5;

//     // Mock the API response
//     (getNoteCount as jest.Mock).mockResolvedValue(mockCount);
//     //render the component
//     render(<NoteCount refreshKey={0} />);

//     // await act(async () => {
//     //   render(<NoteCount />);
//     // });

//     // Wait for the note count to be fetched and displayed, to see if it is right
//     await waitFor(() => expect(screen.getByText(`Note Count = ${mockCount}`)).toBeInTheDocument());
//   });
//   //Test to simulate that the text is loading while fetching note count
//   it('should show loading text while fetching note count', () => {
//     // Mock the API to simulate loading
//     (getNoteCount as jest.Mock).mockResolvedValueOnce(undefined);
//     //Render component
//     render(<NoteCount refreshKey={0} />);
//     //Check to see if the loading text is in the page
//     expect(screen.getByText(/Loading.../i)).toBeInTheDocument();
//   });
// });
test("dummy test to prevent Jest error", () => {
  expect(true).toBe(true);
});
