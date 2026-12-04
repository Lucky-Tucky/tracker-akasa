module.exports = {
  testEnvironment: 'jsdom',
  transform: { '^.+\\.[tj]sx?$': 'babel-jest' },
  setupFilesAfterEnv: ['<rootDir>/src/testSetup.ts'],
  moduleNameMapper: { '\\.(css)$': '<rootDir>/src/styleMock.cjs' },
  testMatch: ['**/*.test.ts', '**/*.test.tsx'],
};
