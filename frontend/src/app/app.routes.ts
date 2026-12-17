import { Routes } from '@angular/router';
import { authGuard } from './guards/auth.guard';
import { Home } from './pages/home/home';
import { Recipes } from './pages/recipes/recipes';
import { RecipeDetail } from './pages/recipe-detail/recipe-detail';
import { Thousand } from './pages/thousand/thousand';
import { Shop } from './pages/coming-soon/shop';
import { Videos } from './pages/coming-soon/videos';
import { Login } from './pages/login/login';
import { Signup } from './pages/signup/signup';
import { Profile } from './pages/profile/profile';
import { FavoritesPage } from './pages/favorites/favorites';
import { MealPlanPage } from './pages/meal-plan/meal-plan';

export const routes: Routes = [
  { path: '', component: Home },
  { path: 'recipes', component: Recipes },
  { path: 'recipes/:slug', component: RecipeDetail },
  { path: 'meal-plan', component: MealPlanPage },
  { path: 'thousand', component: Thousand },
  { path: 'shop', component: Shop },
  { path: 'videos', component: Videos },
  { path: 'login', component: Login },
  { path: 'signup', component: Signup },
  { path: 'profile', component: Profile, canActivate: [authGuard] },
  { path: 'favorites', component: FavoritesPage, canActivate: [authGuard] },
  { path: '**', redirectTo: '' },
];
