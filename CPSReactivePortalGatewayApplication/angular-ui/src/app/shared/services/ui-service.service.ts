import { Injectable } from '@angular/core';
import { Observable, Subject } from 'rxjs';

@Injectable()
export class UIService {
    // protected displayLoader = false;
    displayLoader = new Subject;
    constructor() {
        this.displayLoader.next(false);
     }
    showLoader() {
        this.displayLoader.next(true);
    }

    hideLoader() {
        this.displayLoader.next(false);
    }

    getLoaderState(): Observable<any> {
        return this.displayLoader.asObservable();
    }
}
