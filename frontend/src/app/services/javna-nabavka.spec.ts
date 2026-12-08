import { TestBed } from '@angular/core/testing';

import { JavnaNabavka } from './javna-nabavka';

describe('JavnaNabavka', () => {
  let service: JavnaNabavka;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(JavnaNabavka);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
