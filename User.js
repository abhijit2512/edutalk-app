// api/models/User.js
const mongoose = require('mongoose');

const UserSchema = new mongoose.Schema({
  name:        { type: String, required: true },
  email:       { type: String, required: true, unique: true, lowercase: true, index: true },
  passwordHash:{ type: String, required: true }, // we'll store bcrypt hash
  role:        { type: String, enum: ['consumer', 'creator', 'admin'], default: 'consumer' },
  playlist:    [{ type: mongoose.Schema.Types.ObjectId, ref: 'Video' }]
}, { timestamps: true });

module.exports = mongoose.model('User', UserSchema);
