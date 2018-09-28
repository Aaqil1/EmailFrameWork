import { HttpInterceptor, HttpRequest, HttpHandler, HttpEvent, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Injectable } from '@angular/core';
import { tap } from 'rxjs/operators';
import { UIService } from '../services/ui-service.service';

@Injectable()
export class DataServiceInterceptor implements HttpInterceptor {
    constructor(private uiservice: UIService) { }
    intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
        this.uiservice.showLoader();
        console.log('http request intercepted');
        return next.handle(req)
            .pipe(
                tap(
                    (event: HttpEvent<any>) => {
                        if (event instanceof HttpResponse) {
                            this.uiservice.hideLoader();
                        }
                    },
                    (err: any) => {
                        console.log('http error intercepted');
                        this.uiservice.hideLoader();
                    }
                )
            );
    }
}
