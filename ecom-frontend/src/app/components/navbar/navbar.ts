import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-navbar',
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './navbar.html',
})
export class Navbar {
  private readonly authService = inject(AuthService);

  protected readonly authenticated = this.authService.authenticated;
  protected readonly username = this.authService.username;
  protected readonly isAdmin = this.authService.isAdmin;

  protected login() {
    this.authService.login();
  }

  protected logout() {
    this.authService.logout();
  }
}
