import { Component, OnInit, ViewChild, AfterViewInit } from '@angular/core';
import { NGXLogger } from 'ngx-logger';
import { NgForm } from '../../../../../node_modules/@angular/forms';

import { TemplateRef } from '@angular/core';
import { BsModalService } from 'ngx-bootstrap/modal';
import { BsModalRef } from 'ngx-bootstrap/modal/bs-modal-ref.service';
import { AlertComponent } from 'ngx-bootstrap/alert/alert.component';



@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent implements OnInit, AfterViewInit {

  modalRef: BsModalRef;  
  @ViewChild('f') frm : NgForm;

  constructor(private logger: NGXLogger, private modalService: BsModalService) { }
  onSubmit(form : NgForm) {
    console.log(form.value.rememberme);
    if(form.value.rememberme){
      localStorage.setItem('primeusername', form.value.email);
      localStorage.setItem('primerememberme', form.value.rememberme);
    }
    else{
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
    console.log(user)
     //service call to update password
    this.modalRef.hide();
    this.showAlert();
  }

  alerts: any[] = [];
  showAlert(){
 this.alerts.push({
      type: 'info',
      msg: `An Email has been sent to your mail id.`,
      timeout: 5000
    }); 


  }
  onClosed(dismissedAlert: AlertComponent): void {
    this.alerts = this.alerts.filter(alert => alert !== dismissedAlert);  
  }
  defaultemail="";
  defaultremember = false
  ngOnInit() {
    if(localStorage.getItem('primerememberme')){
      this.defaultemail = localStorage.getItem('primeusername');
     this.defaultremember = true;  
    }
  }

  ngAfterViewInit(){
   
  }

}
