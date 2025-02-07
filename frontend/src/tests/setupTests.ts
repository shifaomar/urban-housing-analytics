import '@testing-library/jest-dom';

jest.spyOn(console, 'error').mockImplementation(() => {});
jest.spyOn(console, 'warn').mockImplementation(() => {});

// Alternatively, suppress specific warnings
jest.spyOn(console, 'error').mockImplementation((message) => {
  if (message.includes('act(...)')) return; // Ignore React's act warning
//   console.error(message); // Log other errors
});