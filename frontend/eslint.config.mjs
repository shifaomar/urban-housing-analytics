import globals from "globals";
import pluginJs from "@eslint/js";
import * as tsParser from "@typescript-eslint/parser";
import tseslint from "typescript-eslint";
import pluginReact from "eslint-plugin-react";
import eslintPluginPrettier from "eslint-plugin-prettier";
import prettierConfig from "eslint-config-prettier";

/** @type {import('eslint').Linter.FlatConfig[]} */
export default [
  {
    ignores: ["src/setupProxy.js"],
  },
  {
    files: ["**/*.{js,mjs,cjs,ts,jsx,tsx}"],
    languageOptions: {
      parser: tsParser, // Use the TypeScript parser
      globals: {
        ...globals.node, // Add Node.js globals
        ...globals.browser, // Add browser globals
      },
    },
    plugins: {
      prettier: eslintPluginPrettier,
    },
    settings: {
      react: {
        version: "detect", // Automatically detects the installed React version
      },
    },
    rules: {
      "prettier/prettier": ["error"],
      "@typescript-eslint/no-explicit-any": ["error"],
      "@typescript-eslint/explicit-module-boundary-types": ["warn"],
    },
  },
  {
    files: ["**/*.ts", "**/*.tsx"],
    languageOptions: {
      parser: tsParser, // Use the TypeScript parser here as well
    },
    rules: {
      "@typescript-eslint/no-explicit-any": ["error"],
      "@typescript-eslint/explicit-module-boundary-types": ["warn"],
    },
  },
  pluginJs.configs.recommended,
  ...tseslint.configs.recommended, // Already includes the plugin
  pluginReact.configs.flat.recommended,
  prettierConfig,
];
