import '@testing-library/jest-dom';

declare const require: (name: string) => Record<string, unknown>;
const nodeUtils = require('node:util');

Object.assign(globalThis, {
  TextDecoder: nodeUtils.TextDecoder,
  TextEncoder: nodeUtils.TextEncoder,
});
