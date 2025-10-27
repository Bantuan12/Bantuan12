// Authority constants
export const AUTHORITIES = {
  ADMIN: 'ROLE_ADMIN',
  USER: 'ROLE_USER',
} as const;

// API endpoints
export const API_URL = '/api';

// Storage keys
export const STORAGE_KEYS = {
  AUTH_TOKEN: 'authToken',
  JHI_AUTH_TOKEN: 'jhi-authenticationToken',
  LANGUAGE: 'language',
} as const;

// App constants
export const APP_DATE_FORMAT = 'DD/MM/YY HH:mm';
export const APP_TIMESTAMP_FORMAT = 'DD/MM/YY HH:mm:ss';
export const APP_LOCAL_DATE_FORMAT = 'DD/MM/YYYY';
export const APP_LOCAL_DATETIME_FORMAT = 'YYYY-MM-DDTHH:mm';
export const APP_WHOLE_NUMBER_FORMAT = '0,0';
export const APP_TWO_DIGITS_AFTER_POINT_NUMBER_FORMAT = '0,0.[00]';

export type Authority = typeof AUTHORITIES[keyof typeof AUTHORITIES];
