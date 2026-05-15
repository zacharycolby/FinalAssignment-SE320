-- Seed cognitive distortions (H2-compatible MERGE syntax)
MERGE INTO cognitive_distortion (id, name, description) VALUES (1, 'All-or-Nothing Thinking', 'Seeing things in black and white, with no middle ground.');
MERGE INTO cognitive_distortion (id, name, description) VALUES (2, 'Overgeneralization', 'Drawing broad conclusions from a single event.');
MERGE INTO cognitive_distortion (id, name, description) VALUES (3, 'Mental Filter', 'Focusing exclusively on one negative detail.');
MERGE INTO cognitive_distortion (id, name, description) VALUES (4, 'Disqualifying the Positive', 'Rejecting positive experiences by insisting they do not count.');
MERGE INTO cognitive_distortion (id, name, description) VALUES (5, 'Jumping to Conclusions', 'Making negative interpretations without supporting facts.');
MERGE INTO cognitive_distortion (id, name, description) VALUES (6, 'Catastrophizing', 'Exaggerating the importance of problems or minimizing abilities.');
MERGE INTO cognitive_distortion (id, name, description) VALUES (7, 'Emotional Reasoning', 'Assuming negative emotions reflect reality.');
MERGE INTO cognitive_distortion (id, name, description) VALUES (8, 'Should Statements', 'Trying to motivate yourself with should and must.');
MERGE INTO cognitive_distortion (id, name, description) VALUES (9, 'Labeling', 'Attaching a negative label to yourself or others.');
MERGE INTO cognitive_distortion (id, name, description) VALUES (10, 'Personalization', 'Blaming yourself for events outside your control.');

-- Seed CBT session modules
MERGE INTO session_module (id, title, description, duration_minutes, category) VALUES (1, 'Introduction to CBT', 'Learn the basics of Cognitive Behavioral Therapy', 30, 'FOUNDATION');
MERGE INTO session_module (id, title, description, duration_minutes, category) VALUES (2, 'Identifying Automatic Thoughts', 'Recognize and record automatic thoughts', 45, 'AWARENESS');
MERGE INTO session_module (id, title, description, duration_minutes, category) VALUES (3, 'Challenging Negative Thoughts', 'Techniques for questioning distorted thinking', 45, 'RESTRUCTURING');
MERGE INTO session_module (id, title, description, duration_minutes, category) VALUES (4, 'Behavioral Activation', 'Scheduling pleasant activities to improve mood', 30, 'BEHAVIORAL');
MERGE INTO session_module (id, title, description, duration_minutes, category) VALUES (5, 'Relaxation Techniques', 'Progressive muscle relaxation and mindfulness', 30, 'COPING');

-- Seed coping strategies
MERGE INTO coping_strategy (id, title, description, category) VALUES (1, 'Deep Breathing', 'Breathe in for 4 counts, hold for 4, out for 4', 'RELAXATION');
MERGE INTO coping_strategy (id, title, description, category) VALUES (2, 'Grounding 5-4-3-2-1', 'Name 5 things you see, 4 you hear, 3 you can touch, 2 you smell, 1 you taste', 'GROUNDING');
MERGE INTO coping_strategy (id, title, description, category) VALUES (3, 'Progressive Muscle Relaxation', 'Tense and release each muscle group', 'RELAXATION');
MERGE INTO coping_strategy (id, title, description, category) VALUES (4, 'Journaling', 'Write down your thoughts and feelings', 'REFLECTION');
MERGE INTO coping_strategy (id, title, description, category) VALUES (5, 'Reach Out', 'Call a trusted friend or family member', 'SOCIAL');
