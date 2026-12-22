import { TestBed } from '@angular/core/testing';

import { Abonnements } from './abonnements';

describe('Abonnements', () => {
  let service: Abonnements;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(Abonnements);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});

