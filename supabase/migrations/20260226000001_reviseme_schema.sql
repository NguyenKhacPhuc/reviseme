-- ReviseMe: Interview prep tables
-- Documents: stores uploaded JD/CV files and extracted text
create table if not exists public.documents (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  type text not null check (type in ('jd', 'cv')),
  filename text not null,
  storage_path text not null,
  extracted_text text,
  created_at timestamptz default now()
);

-- Sessions: practice session linking JD + optional CV
create table if not exists public.sessions (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  jd_id uuid not null references public.documents(id),
  cv_id uuid references public.documents(id),
  title text,
  status text not null default 'pending' check (status in ('pending','generating','ready','in_progress','completed')),
  score numeric(3,1),
  created_at timestamptz default now()
);

-- Questions: AI-generated interview questions
create table if not exists public.questions (
  id uuid primary key default gen_random_uuid(),
  session_id uuid not null references public.sessions(id) on delete cascade,
  ordinal int not null,
  content text not null,
  category text check (category in ('technical', 'behavioral', 'situational')),
  created_at timestamptz default now()
);

-- Answers: user responses with AI feedback
create table if not exists public.answers (
  id uuid primary key default gen_random_uuid(),
  question_id uuid not null references public.questions(id) on delete cascade,
  user_id uuid not null references auth.users(id) on delete cascade,
  content text not null,
  feedback text,
  score int check (score between 1 and 10),
  created_at timestamptz default now()
);

-- RLS
alter table public.documents enable row level security;
create policy "Users manage own documents" on public.documents
  for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

alter table public.sessions enable row level security;
create policy "Users manage own sessions" on public.sessions
  for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

alter table public.questions enable row level security;
create policy "Users access own session questions" on public.questions
  for all using (session_id in (select id from public.sessions where user_id = auth.uid()));

alter table public.answers enable row level security;
create policy "Users manage own answers" on public.answers
  for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

-- Storage bucket for uploads
insert into storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
values ('uploads', 'uploads', false, 5242880, array['application/pdf', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', 'text/plain'])
on conflict (id) do nothing;

-- Storage policies
create policy "Users upload own files" on storage.objects
  for insert with check (bucket_id = 'uploads' and (storage.foldername(name))[1] = auth.uid()::text);

create policy "Users read own files" on storage.objects
  for select using (bucket_id = 'uploads' and (storage.foldername(name))[1] = auth.uid()::text);

create policy "Users delete own files" on storage.objects
  for delete using (bucket_id = 'uploads' and (storage.foldername(name))[1] = auth.uid()::text);

-- Indexes
create index idx_documents_user_id on public.documents(user_id);
create index idx_sessions_user_id on public.sessions(user_id);
create index idx_questions_session_id on public.questions(session_id);
create index idx_answers_question_id on public.answers(question_id);
