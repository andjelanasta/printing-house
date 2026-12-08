import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MojeNabavke } from './moje-nabavke';

describe('MojeNabavke', () => {
  let component: MojeNabavke;
  let fixture: ComponentFixture<MojeNabavke>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MojeNabavke]
    })
    .compileComponents();

    fixture = TestBed.createComponent(MojeNabavke);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
