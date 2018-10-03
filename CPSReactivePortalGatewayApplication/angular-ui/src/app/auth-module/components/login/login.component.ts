import { Component, OnInit, ViewChild } from '@angular/core';
import { NGXLogger } from 'ngx-logger';
import { NgForm } from '../../../../../node_modules/@angular/forms';

import { TemplateRef } from '@angular/core';
import { BsModalService } from 'ngx-bootstrap/modal';
import { BsModalRef } from 'ngx-bootstrap/modal/bs-modal-ref.service';
import { AlertComponent } from 'ngx-bootstrap/alert/alert.component';
import { HttpClient, HttpHeaders } from '@angular/common/http';


@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent implements OnInit {

  modalRef: BsModalRef;
  @ViewChild('f') frm: NgForm;
  alerts: any[] = [];
  defaultemail = '';
  defaultremember = false;

  constructor(private logger: NGXLogger, private modalService: BsModalService,
  private http: HttpClient) { }

  onSubmit(form: NgForm) {
    const httpOptions = {
      headers: new HttpHeaders({
        'Content-Type':  'application/x-www-form-urlencoded'
      })};

	let body = new URLSearchParams();
	body.set('username', form.value.email);
	body.set('password', form.value.password);

    this.http.post('./login',body.toString() , httpOptions)
      .subscribe();

    if (form.value.rememberme) {
      localStorage.setItem('primeusername', form.value.email);
      localStorage.setItem('primerememberme', form.value.rememberme);
    } else {
      localStorage.removeItem('primeusername');
      localStorage.removeItem('primerememberme');
    }
  }
  openModal(template: TemplateRef<any>) {
    this.modalRef = this.modalService.show(template, {
      class: 'modal-dialog-centered'
    });
  }

  closeModal(user) {
     // service call to update password
    this.modalRef.hide();
    this.showAlert();
  }

  showAlert() {
 this.alerts.push({
      type: 'info',
      msg: `An Email has been sent to your mail id.`,
      timeout: 5000
    });


  }
  onClosed(dismissedAlert: AlertComponent): void {
    this.alerts = this.alerts.filter(alert => alert !== dismissedAlert);
  }

  ngOnInit() {
    if (localStorage.getItem('primerememberme')) {
      this.defaultemail = localStorage.getItem('primeusername');
     this.defaultremember = true;
    }
  }


}
