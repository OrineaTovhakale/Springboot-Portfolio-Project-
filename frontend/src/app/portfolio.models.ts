export interface Profile {
  name: string;
  title: string;
  tagline: string;
  biography: string;
}

export interface Project {
  name: string;
  description: string;
  role: string;
  technologies: string[];
  contributions: string[];
  liveUrl: string;
  /** Optional project screenshot / thumbnail. Add real images later. */
  thumbnailUrl?: string;
}

export interface AboutEducation {
  institution: string;
  qualification: string;
  period: string;
  highlights: string[];
  coursework: string[];
}

export interface AboutExperience {
  title: string;
  organisation: string;
  period: string;
  location: string;
  description: string;
  highlights: string[];
}

export interface AboutContent {
  summary: string;
  education: AboutEducation[];
  experience: AboutExperience[];
  languages: string[];
  tools: string[];
}

export interface ContactMessage {
  name: string;
  email: string;
  message: string;
}

export interface ContactReceipt {
  id: number;
  receivedAt: string;
}
