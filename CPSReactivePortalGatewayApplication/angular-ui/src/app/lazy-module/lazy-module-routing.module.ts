import { NgModule, Component } from '@angular/core';
import { Routes, RouterModule } from '@angular/router';
import { LazyComponent } from './components/lazy/lazy.component';
// import { ModuleWithProviders } from '@angular/core';

const routes = [{ path: '' , component: LazyComponent}];
 @NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
// export const AppRouting: ModuleWithProviders = RouterModule.forRoot(appRoutes);
export class LazyModuleRoutingModule { }
