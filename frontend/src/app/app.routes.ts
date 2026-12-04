import { Routes } from '@angular/router';
import { Home } from './pages/home/home';
import { Recipes } from './pages/recipes/recipes';
import { RecipeDetail } from './pages/recipe-detail/recipe-detail';
import { Thousand } from './pages/thousand/thousand';
import { Shop } from './pages/coming-soon/shop';
import { Videos } from './pages/coming-soon/videos';

export const routes: Routes = [
  { path: '', component: Home },
  { path: 'recipes', component: Recipes },
  { path: 'recipes/:slug', component: RecipeDetail },
  { path: 'thousand', component: Thousand },
  { path: 'shop', component: Shop },
  { path: 'videos', component: Videos },
  { path: '**', redirectTo: '' },
];
