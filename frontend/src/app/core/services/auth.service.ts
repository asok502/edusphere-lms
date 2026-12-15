import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AuthResponse, LoginRequest, RegisterRequest, User, UserRole } from '../models';

const STORAGE_KEY = 'edusphere_auth';

interface StoredSession {
  token: string;
  user: User;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly currentUserSubject: BehaviorSubject<User | null>;
  readonly currentUser$: Observable<User | null>;

  private token: string | null = null;

  constructor(private readonly http: HttpClient) {
    const session = this.restoreSession();
    this.token = session?.token ?? null;
    this.currentUserSubject = new BehaviorSubject<User | null>(session?.user ?? null);
    this.currentUser$ = this.currentUserSubject.asObservable();
  }

  get currentUser(): User | null {
    return this.currentUserSubject.value;
  }

  get authToken(): string | null {
    return this.token;
  }

  get isLoggedIn(): boolean {
    return this.currentUserSubject.value !== null;
  }

  hasRole(role: UserRole): boolean {
    return this.currentUserSubject.value?.role === role;
  }

  login(request: LoginRequest): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${environment.apiUrl}/auth/login`, request)
      .pipe(tap((res) => this.persistSession(res)));
  }

  register(request: RegisterRequest): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${environment.apiUrl}/auth/register`, request)
      .pipe(tap((res) => this.persistSession(res)));
  }

  logout(): void {
    this.token = null;
    this.currentUserSubject.next(null);
    localStorage.removeItem(STORAGE_KEY);
  }

  private persistSession(res: AuthResponse): void {
    this.token = res.token;
    const user: User = { id: res.id, name: res.name, email: res.email, role: res.role };
    this.currentUserSubject.next(user);
    localStorage.setItem(STORAGE_KEY, JSON.stringify({ token: res.token, user } satisfies StoredSession));
  }

  private restoreSession(): StoredSession | null {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) {
      return null;
    }
    try {
      return JSON.parse(raw) as StoredSession;
    } catch {
      // Corrupt or outdated payload shape from a previous build -- ignore it.
      localStorage.removeItem(STORAGE_KEY);
      return null;
    }
  }
}
