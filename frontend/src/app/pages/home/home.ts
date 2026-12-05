import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Logo } from '../../components/logo/logo';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [RouterLink, Logo],
  templateUrl: './home.html',
  styleUrl: './home.scss',
})
export class Home {}
