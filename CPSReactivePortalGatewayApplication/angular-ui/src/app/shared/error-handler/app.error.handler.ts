import { ErrorHandler, Injectable, NgZone  } from '@angular/core';
import { NGXLogger } from 'ngx-logger';
import { MatSnackBar } from '@angular/material';

@Injectable()
export class AppErrorHandler implements ErrorHandler {

    constructor(
        private logger: NGXLogger,
        private snackBar: MatSnackBar,
        private zone: NgZone
    ) {}
    handleError(error) {
        this.zone.run(() => {
        this.showErrorMessageSnackBar(error.message);
        });
        this.logger.error(error);
    }
    showErrorMessageSnackBar(errorMessage) {
        this.snackBar.open(errorMessage , null, {
            duration: 3000
        });
    }
}
