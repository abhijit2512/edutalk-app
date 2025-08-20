// api/server.js
require('dotenv').config();
const express = require('express');
const cors = require('cors');
const { connectDB } = require('./db'); // ✅ only import; do NOT redeclare elsewhere

const app = express();
app.use(cors());
app.use(express.json());

// ---------------- Demo in-memory data (works even without MongoDB) ----------------
let videos = [
  {
    id: 'v1',
    title: 'Intro to Fractions',
    publisher: 'EDUTALK',
    producer: 'Team A',
    genre: 'Education',
    age: 'G',
    playbackUrl: 'https://www.w3schools.com/html/mov_bbb.mp4',
    comments: [{ text: 'Great lesson!' }],
    ratings: [5, 4]
  }
];

let shorts = [
  { id: 's1', title: 'Prime Numbers Trick', url: 'https://www.youtube.com/shorts/J8CwlpEwHoA', likes: 2, comments: [{ text:'Nice!' }] },
  { id: 's2', title: 'Fast Science Fact',  url: 'https://youtube.com/shorts/YZ8-GmTT7uM?si=M31ORJNKguaAl9zk', likes: 1, comments: [] },
  { id: 's3', title: 'Quick Maths Hack',  url: 'https://youtube.com/shorts/YQWTW3TwueI?si=DvRyAJkoiHUXMD97', likes: 3, comments: [] }
];

const avg = a => (a && a.length ? +(a.reduce((s,x)=>s+x,0)/a.length).toFixed(2) : null);

// ---------------- Health / Root ----------------
app.get('/', (_req, res) => {
  res.type('text').send('EDUTALK API is alive. Try /health, /videos or /shorts');
});
app.get('/health', (_req, res) => {
  res.json({ ok: true, app: 'EDUTALK', time: new Date().toISOString() });
});

// ---------------- Videos (dashboard) ----------------
app.get('/videos', (_req, res) => {
  res.json({
    items: videos.map(v => ({
      id: v.id,
      title: v.title,
      publisher: v.publisher,
      producer: v.producer,
      genre: v.genre,
      age: v.age,
      playbackUrl: v.playbackUrl,
      comments: v.comments,
      avgRating: avg(v.ratings)
    }))
  });
});

app.post('/videos', (req, res) => {
  const { title, playbackUrl, publisher='EDUTALK', producer='Team', genre='Education', age='G' } = req.body || {};
  if (!title || !playbackUrl) return res.status(400).json({ error: 'title & playbackUrl required' });
  const id = 'v' + (videos.length + 1);
  videos.unshift({ id, title, publisher, producer, genre, age, playbackUrl, comments: [], ratings: [] });
  res.json({ ok: true, id });
});

app.post('/videos/:id/comments', (req, res) => {
  const v = videos.find(x => x.id === req.params.id);
  if (!v) return res.status(404).json({ error: 'not found' });
  const { text } = req.body || {};
  if (!text) return res.status(400).json({ error: 'text required' });
  v.comments.push({ text });
  res.json({ ok: true, count: v.comments.length });
});

app.post('/videos/:id/ratings', (req, res) => {
  const v = videos.find(x => x.id === req.params.id);
  if (!v) return res.status(404).json({ error: 'not found' });
  const n = Number((req.body || {}).value);
  if (!(n >= 1 && n <= 5)) return res.status(400).json({ error: 'rating 1-5' });
  v.ratings.push(n);
  res.json({ ok: true, avg: avg(v.ratings) });
});

// ---------------- Shorts feed ----------------
app.get('/shorts', (_req, res) => res.json({ items: shorts }));

app.post('/shorts', (req, res) => {
  const { title, url } = req.body || {};
  if (!title || !url) return res.status(400).json({ error: 'title & url required' });
  const id = 's' + (shorts.length + 1);
  shorts.unshift({ id, title, url, likes: 0, comments: [] });
  res.json({ ok: true, id });
});

app.post('/shorts/:id/like', (req, res) => {
  const s = shorts.find(x => x.id === req.params.id);
  if (!s) return res.status(404).json({ error: 'not found' });
  s.likes++;
  res.json({ ok: true, likes: s.likes });
});

app.post('/shorts/:id/comments', (req, res) => {
  const s = shorts.find(x => x.id === req.params.id);
  if (!s) return res.status(404).json({ error: 'not found' });
  const { text } = req.body || {};
  if (!text) return res.status(400).json({ error: 'text required' });
  s.comments.push({ text });
  res.json({ ok: true, count: s.comments.length });
});

// ---------------- Start ----------------
const PORT = process.env.PORT || 3000;
(async () => {
  await connectDB(); // will connect if MONGO_URL is set; otherwise memory mode
  app.listen(PORT, () =>
    console.log(`EDUTALK API running at http://127.0.0.1:${PORT}`)
  );
})();
