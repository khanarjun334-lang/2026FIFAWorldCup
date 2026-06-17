import { apiRequest, createApiClient } from './client';

type ApiClientFactoryOptions = {
  baseUrl?: string;
  fetcher?: typeof fetch;
};

export type PageResult<T> = {
  page: number;
  pageSize: number;
  total: number;
  list: T[];
};

export type PublicSearchEntityType = 'competition' | 'team' | 'player' | 'match';

export type PublicSearchResult = {
  type: PublicSearchEntityType | string;
  id: number;
  title: string;
  subtitle: string;
  targetUrl: string;
};

export type PublicSearchResponse = {
  list: PublicSearchResult[];
};

export type PublicTeam = {
  id: number;
  competitionId: number;
  name: string;
  country: string;
  coachName: string;
  formation: string;
  publishStatus: string;
};

export type PublicTeamSquadPlayer = {
  playerId: number;
  name: string;
  position: string;
  shirtNumber: number;
  profileScore: number;
};

export type PublicTeamSquad = {
  teamId: number;
  formation: string;
  starters: PublicTeamSquadPlayer[];
  substitutes: PublicTeamSquadPlayer[];
};

export type PublicTeamScheduleMatch = {
  matchId: number;
  competitionId: number;
  opponentTeamId: number;
  opponentName: string;
  homeAway: 'HOME' | 'AWAY' | string;
  matchTime: string;
  stageName: string;
  status: string;
};

export type PublicMatch = {
  id: number;
  competitionId: number;
  homeTeamId: number;
  awayTeamId: number;
  homeTeamName: string;
  awayTeamName: string;
  matchTime: string;
  venue: string;
  stageName: string;
  status: string;
  score: string | null;
  keyEvents: unknown;
};

export type PublicTeamBundle = {
  schedule: PageResult<PublicTeamScheduleMatch>;
  squad: PublicTeamSquad;
  team: PublicTeam;
};

type PublicSearchQuery = {
  q: string;
  types?: PublicSearchEntityType[];
};

type PublicMatchQuery = {
  competitionId?: number;
  page?: number;
  pageSize?: number;
  status?: string;
  teamId?: number;
};

function appendQuery(path: string, query: Record<string, string | number | undefined>) {
  const params = new URLSearchParams();
  for (const [key, value] of Object.entries(query)) {
    if (value !== undefined && value !== '') {
      params.set(key, String(value));
    }
  }
  const queryString = params.toString();
  return queryString ? `${path}?${queryString}` : path;
}

export function createPublicApi(options: ApiClientFactoryOptions = {}) {
  const client = createApiClient(options);
  const request = options.fetcher || options.baseUrl ? client.request : apiRequest;

  return {
    search(query: PublicSearchQuery) {
      return request<PublicSearchResponse>(appendQuery('/api/public/search', {
        q: query.q,
        types: query.types?.join(',')
      }));
    },
    listMatches(query: PublicMatchQuery = {}) {
      return request<PageResult<PublicMatch>>(appendQuery('/api/public/matches', query));
    },
    getMatch(matchId: number) {
      return request<PublicMatch>(`/api/public/matches/${matchId}`);
    },
    getTeam(teamId: number) {
      return request<PublicTeam>(`/api/public/teams/${teamId}`);
    },
    getTeamSquad(teamId: number) {
      return request<PublicTeamSquad>(`/api/public/teams/${teamId}/squad`);
    },
    listTeamSchedule(teamId: number, query: Pick<PublicMatchQuery, 'page' | 'pageSize'> = {}) {
      return request<PageResult<PublicTeamScheduleMatch>>(appendQuery(`/api/public/teams/${teamId}/schedule`, query));
    },
    async getTeamBundle(teamId: number) {
      const team = await this.getTeam(teamId);
      const squad = await this.getTeamSquad(teamId);
      const schedule = await this.listTeamSchedule(teamId);
      return { schedule, squad, team };
    }
  };
}

export const publicApi = createPublicApi();
