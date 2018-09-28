import { Component, OnInit } from '@angular/core';
import { NGXLogger } from 'ngx-logger';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-welcome',
  templateUrl: './welcome.component.html',
  styleUrls: ['./welcome.component.css']
})
export class WelcomeComponent implements OnInit {

  constructor(private logger: NGXLogger, private http: HttpClient) { }

  ngOnInit() {
    //  delete following code - this is just for demo purpose of ng logger & api call given by ngx logger
    // this.logger.debug('Debug message - Test message');
    // this.logger.info('Info message - Test message');
    // this.logger.error('Error message - Test message');
    // this.logger.warn('Warn message - Test message');
    this.http.get('/api/fakecall').subscribe();
    // throw Error('Testing error message from welcome');

  }

}
