package com.pschat.pschatapp.domain.model

enum class Theme { LIGHT, DARK, SYSTEM }
enum class ChatType { Direct, Group }

enum class PresenceState { Online, Offline, Away }
enum class MessageType { Text, Image, Video, Audio, File,Gif, Location }

enum class DeliveryStatus { Queued, Sent, Read, Failed }

enum class StoryType { Image, Video, Text }