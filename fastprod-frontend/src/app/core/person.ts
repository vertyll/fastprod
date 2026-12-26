import { Role } from './session/role';

/** A person as the back end sends them, whether the signed-in one or an employee. */
export interface Person {
  id: string;
  first_name: string;
  last_name: string;
  email: string;
  roles: Role[];
  is_verified: boolean;
  picture_url: string | null;
}

export function fullName({ first_name, last_name }: Pick<Person, 'first_name' | 'last_name'>): string {
  return `${first_name} ${last_name}`;
}
