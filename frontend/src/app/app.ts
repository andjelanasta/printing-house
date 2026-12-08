import { Component, inject, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { TestService } from './services/test-service';
import { Header } from './header/header';


@Component({
  selector: 'app-root',
  imports: [RouterOutlet, Header],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  title="New app"




  
}
