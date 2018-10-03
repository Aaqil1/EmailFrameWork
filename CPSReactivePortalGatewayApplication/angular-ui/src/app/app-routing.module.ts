import { NgModule } from '@angular/core';
import { Routes, RouterModule } from '@angular/router';
import { WelcomeComponent } from './core-module/components/welcome/welcome.component';
import { LoginComponent } from './auth-module/components/login/login.component';

const routes: Routes = [
  // {path: '' , pathMatch: 'full',  redirectTo: 'login'},
  {path: '' , redirectTo: 'index.html', pathMatch: 'prefix'},
  {path: 'index.html' , component: LoginComponent},
  {path: 'welcome' , component: WelcomeComponent},
  {path: 'lazy', loadChildren: './lazy-module/lazy-module.module#LazyModuleModule' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})

export class AppRoutingModule { }
