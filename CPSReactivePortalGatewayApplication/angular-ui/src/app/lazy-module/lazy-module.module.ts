import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';

import { LazyModuleRoutingModule } from './lazy-module-routing.module';
import { LazyComponent } from './components/lazy/lazy.component';
import { MaterialModule } from './../shared/modules/material.module';

@NgModule({
  imports: [
    CommonModule,
    LazyModuleRoutingModule,
    MaterialModule
  ],
  declarations: [LazyComponent]
})
export class LazyModuleModule { }
