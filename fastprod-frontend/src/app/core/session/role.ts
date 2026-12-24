/** The roles an account may hold, as the back end names them; `roles.<name>` is the text of each. */
export const ROLES = ['EMPLOYEE', 'MANAGER', 'ADMIN', 'USER'] as const;
export type Role = (typeof ROLES)[number];
