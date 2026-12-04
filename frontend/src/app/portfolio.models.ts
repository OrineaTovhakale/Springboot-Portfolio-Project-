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

export interface EducationItem {
  institution: string;
  qualification: string;
  period: string;
  details?: string;
}

export interface TimelineItem {
  year: string;
  title: string;
  organisation: string;
  description: string;
  type: 'work' | 'education' | 'milestone';
}

export interface SoftSkill {
  name: string;
  description: string;
}

export interface AboutContent {
  education: EducationItem[];
  timeline: TimelineItem[];
  softSkills: SoftSkill[];
  summary: string;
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
