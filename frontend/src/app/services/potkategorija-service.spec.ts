import { TestBed } from '@angular/core/testing';

import { PotkategorijaService } from './potkategorija-service';

describe('PotkategorijaService', () => {
  let service: PotkategorijaService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(PotkategorijaService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
