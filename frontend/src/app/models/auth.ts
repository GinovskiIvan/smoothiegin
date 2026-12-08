export interface UserProfile {
  email: string;
  displayName: string;
  dailyProteinGoal: number | null;
  dailyCalorieGoal: number | null;
}

export interface AuthResponse {
  token: string;
  user: UserProfile;
}

export interface SignupRequest {
  email: string;
  password: string;
  displayName: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface UpdateProfileRequest {
  displayName: string;
  dailyProteinGoal: number | null;
  dailyCalorieGoal: number | null;
}
