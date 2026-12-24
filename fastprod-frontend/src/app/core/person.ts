import { Role } from './session/role';

/** A person as the back end sends them, whether the signed-in one or an employee. */
export interface Person {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  roles: Role[];
  isVerified: boolean;
  pictureUrl: string | null;
}

export function fullName({ firstName, lastName }: Pick<Person, 'firstName' | 'lastName'>): string {
  return `${firstName} ${lastName}`;
}
