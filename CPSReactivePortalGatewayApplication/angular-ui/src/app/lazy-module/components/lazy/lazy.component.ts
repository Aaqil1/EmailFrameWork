import { Component, OnInit } from '@angular/core';
import { NGXLogger } from 'ngx-logger';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-lazy',
  templateUrl: './lazy.component.html',
  styleUrls: ['./lazy.component.css']
})
export class LazyComponent implements OnInit {

  constructor(private logger: NGXLogger, private http: HttpClient) { }

  ngOnInit() {
    // delete below logger entires, this is for demo purpose
    // this.logger.info('component loaded in lazy mode');
      // this.logger.error('Error Message api test');
    this.http.get('/api/fakecall').subscribe();
  }

}
