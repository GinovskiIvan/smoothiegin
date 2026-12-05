import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Logo } from '../components/logo/logo';

interface FooterLink {
  label: string;
  path: string;
  query?: Record<string, string>;
}

interface FooterColumn {
  id: string;
  title: string;
  links: FooterLink[];
}

@Component({
  selector: 'app-footer',
  standalone: true,
  imports: [RouterLink, Logo],
  templateUrl: './footer.html',
  styleUrl: './footer.scss',
})
export class Footer {
  readonly year = new Date().getFullYear();

  readonly columns: FooterColumn[] = [
    {
      id: 'footer-explore',
      title: 'Explore',
      links: [
        { label: 'Recipes', path: '/recipes' },
        { label: 'High protein', path: '/recipes', query: { dietary: 'high-protein' } },
        { label: '1000-lb Club', path: '/thousand' },
      ],
    },
    {
      id: 'footer-goals',
      title: 'Browse by goal',
      links: [
        { label: 'Post-workout', path: '/recipes', query: { goal: 'post-workout' } },
        { label: 'Pre-workout', path: '/recipes', query: { goal: 'pre-workout' } },
        { label: 'Muscle gain', path: '/recipes', query: { goal: 'muscle-gain' } },
      ],
    },
    {
      id: 'footer-soon',
      title: 'Coming soon',
      links: [
        { label: 'Shop', path: '/shop' },
        { label: 'Workout videos', path: '/videos' },
      ],
    },
  ];
}
