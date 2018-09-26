import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';

import { AppRoutingModule } from './app-routing.module';
import { AuthModule } from './auth-module/auth.module';

import { AppComponent } from './app.component';
import { WelcomeComponent } from './core-module/components/welcome/welcome.component';
import { MaterialModule } from './shared/modules/material.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { LoggerModule, NgxLoggerLevel } from 'ngx-logger';
import { ErrorHandler } from '@angular/core';
import { AppErrorHandler } from './shared/error-handler/app.error.handler';
import { HttpClientModule, HTTP_INTERCEPTORS } from '@angular/common/http';
import { DataServiceInterceptor } from './shared/interceptors/data-service.interceptor';
import { UIService } from './shared/services/ui-service.service';
import { ProgressSpinnerDialogComponent } from './shared/components/progress-spinner-dialog/progress-spinner-dialog.component';

@NgModule({
  declarations: [
    AppComponent,
    WelcomeComponent,
    ProgressSpinnerDialogComponent
  ],
  imports: [
    BrowserModule,
    AuthModule,
    AppRoutingModule,
    BrowserAnimationsModule,
    FormsModule,
    ReactiveFormsModule,
    MaterialModule,
    HttpClientModule,
    LoggerModule.forRoot({ serverLoggingUrl: '/api/logs', level: NgxLoggerLevel.DEBUG, serverLogLevel: NgxLoggerLevel.OFF })
    // set NgxLoggerLevel tp post error to backend
  ],
  providers: [
    UIService,
    { provide: ErrorHandler, useClass: AppErrorHandler },
    { provide: HTTP_INTERCEPTORS, useClass: DataServiceInterceptor, multi: true }
  ],
  bootstrap: [AppComponent],
  entryComponents: [ProgressSpinnerDialogComponent]
})
export class AppModule { }
