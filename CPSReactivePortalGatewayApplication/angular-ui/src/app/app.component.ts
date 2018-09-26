import { UIService } from './shared/services/ui-service.service';
import { ProgressSpinnerDialogComponent } from './shared/components/progress-spinner-dialog/progress-spinner-dialog.component';
import { MatDialog, MatDialogRef } from '@angular/material';
import { Component, OnInit, OnDestroy } from '@angular/core';
import { AfterViewInit } from '@angular/core';
import { ChangeDetectorRef } from '@angular/core';
import { Observable } from 'rxjs';


@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent implements OnInit, OnDestroy, AfterViewInit {
  private subscription;
  constructor(protected uiservice: UIService, private dialog: MatDialog) {

  }
  dialogRef: MatDialogRef<ProgressSpinnerDialogComponent>;

  ngOnInit() {
    this.subscription = this.uiservice.getLoaderState().subscribe(
      message => {
        if (message) {
          setTimeout(() => {
            this.dialogRef = this.dialog.open(ProgressSpinnerDialogComponent, {
              panelClass: 'transparent',
              disableClose: true
            });
          }
          );
        } else {
          const that = this;
          setTimeout(function () { that.dialogRef.close(); }, 1000);
        }
      });
  }

  ngAfterViewInit() {

  }
  ngOnDestroy() {
    this.subscription.unsubscribe();
  }
}
