// api/models/Video.js
const mongoose = require('mongoose');

const CommentSchema = new mongoose.Schema({
  user: { type: mongoose.Schema.Types.ObjectId, ref: 'User' }, // optional
  name: String,                     // denormalized display name
  text: { type: String, required: true },
  time: { type: Date, default: Date.now }
}, { _id: false });

const VideoSchema = new mongoose.Schema({
  title:       { type: String, required: true },
  publisher:   { type: String, default: 'EDUTALK' },
  producer:    { type: String, default: 'Team' },
  genre:       { type: String, default: 'Education', index: true },
  age:         { type: String, default: 'G' },
  playbackUrl: { type: String, required: true }, // MP4/HLS URL or YouTube id later
  isShort:     { type: Boolean, default: true }, // true = short feed item
  likes:       [{ type: mongoose.Schema.Types.ObjectId, ref: 'User' }],
  comments:    [CommentSchema],
  uploadedBy:  { type: mongoose.Schema.Types.ObjectId, ref: 'User' }
}, { timestamps: true });

VideoSchema.virtual('likesCount').get(function () {
  return (this.likes && this.likes.length) || 0;
});

module.exports = mongoose.model('Video', VideoSchema);
