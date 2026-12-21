import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Tracabilite } from './tracabilite';

describe('Tracabilite', () => {
  let component: Tracabilite;
  let fixture: ComponentFixture<Tracabilite>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Tracabilite],
    }).compileComponents();

    fixture = TestBed.createComponent(Tracabilite);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
