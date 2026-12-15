import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { QuizService } from '../../../core/services/quiz.service';
import { ToastService } from '../../../core/services/toast.service';
import { Quiz, QuizAnswer, QuizResult } from '../../../core/models';

type OptionKey = 'A' | 'B' | 'C' | 'D';

@Component({
  selector: 'app-quiz',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './quiz.component.html',
  styleUrl: './quiz.component.scss',
})
export class QuizComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly quizService = inject(QuizService);
  private readonly toast = inject(ToastService);

  private courseId = 0;

  readonly quiz = signal<Quiz | null>(null);
  readonly answers = signal<Record<number, OptionKey>>({});
  readonly result = signal<QuizResult | null>(null);
  readonly isLoading = signal(true);
  readonly isSubmitting = signal(false);
  readonly noQuizAvailable = signal(false);

  protected readonly optionKeys: OptionKey[] = ['A', 'B', 'C', 'D'];

  ngOnInit(): void {
    this.courseId = Number(this.route.snapshot.paramMap.get('courseId'));
    this.quizService.getForCourse(this.courseId).subscribe({
      next: (quiz) => {
        this.quiz.set(quiz);
        this.isLoading.set(false);
      },
      error: () => {
        this.noQuizAvailable.set(true);
        this.isLoading.set(false);
      },
    });
  }

  selectAnswer(questionId: number, option: OptionKey): void {
    this.answers.update((current) => ({ ...current, [questionId]: option }));
  }

  optionLabel(question: Quiz['questions'][number], option: OptionKey): string {
    switch (option) {
      case 'A':
        return question.optionA;
      case 'B':
        return question.optionB;
      case 'C':
        return question.optionC;
      case 'D':
        return question.optionD;
    }
  }

  get allAnswered(): boolean {
    const quiz = this.quiz();
    if (!quiz) {
      return false;
    }
    return quiz.questions.every((q) => this.answers()[q.id] !== undefined);
  }

  submit(): void {
    const quiz = this.quiz();
    if (!quiz || !this.allAnswered) {
      this.toast.error('Please answer every question before submitting.');
      return;
    }

    const submittedAnswers: QuizAnswer[] = quiz.questions.map((q) => ({
      questionId: q.id,
      selectedOption: this.answers()[q.id],
    }));

    this.isSubmitting.set(true);
    this.quizService.submit(quiz.id, { answers: submittedAnswers }).subscribe({
      next: (res) => {
        this.result.set(res);
        this.isSubmitting.set(false);
      },
      error: (err) => {
        this.isSubmitting.set(false);
        this.toast.error(err.error?.message ?? 'Could not submit quiz. Please try again.');
      },
    });
  }
}
