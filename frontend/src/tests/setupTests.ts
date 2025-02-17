// import "@testing-library/jest-dom";

// // Suppress console.error and console.warn globally
// jest.spyOn(console, "error").mockImplementation((message) => {
//   if (typeof message === "string" && message.includes("act(...)")) {
//     return; // Ignore React Testing Library act warnings
//   }
//   // Uncomment if you need to debug
//   // console.log("Intercepted error:", message);
// });

// jest.spyOn(console, "warn").mockImplementation((message) => {
//   if (typeof message === "string" && message.includes("Some known warning")) {
//     return; // Ignore specific known warnings if needed
//   }
// });

import '@testing-library/jest-dom';

global.ResizeObserver = class {
  observe() {}
  unobserve() {}
  disconnect() {}
};

jest.spyOn(console, 'error').mockImplementation(() => {});
jest.spyOn(console, 'warn').mockImplementation(() => {});