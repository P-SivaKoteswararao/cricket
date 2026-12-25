import { describe, expect, it } from 'vitest';
import { render, screen } from '@testing-library/react';
import LiveScoreboardHeader from '../components/scoreboard/LiveScoreboardHeader';
import LeaderboardView from '../components/leaderboard/LeaderboardView';

describe('LiveScoreboardHeader', () => {
  it('renders live score, overs, run rate, and recent ball chips', () => {
    const detail = {
      match: {
        id: 'demo',
        title: 'India XI vs Australia XI',
        seriesName: 'Champions Trophy',
        venue: 'MCG',
        format: 'T20',
        status: 'LIVE',
        oversPerInnings: 20,
        teamAName: 'India XI',
        teamAShortName: 'IND',
        teamAColor: '#1D4ED8',
        teamBName: 'Australia XI',
        teamBShortName: 'AUS',
        teamBColor: '#EAB308',
        innings1Runs: 95,
        innings1Wickets: 2,
        innings1Overs: '10.4',
        innings2Runs: 0,
        innings2Wickets: 0,
        innings2Overs: '0.0',
        currentInnings: 1,
        currentRunRate: 8.91,
        requiredRunRate: null,
        target: null,
        lastSeq: 64,
        statusText: 'IND batting live',
      },
      partnershipRuns: 41,
      partnershipBalls: 25,
      totalFours: 9,
      totalSixes: 4,
    };
    const balls = [
      { seq: 64, badge: '6', overBallLabel: '10.4', commentaryText: 'Huge six!' },
      { seq: 63, badge: '4', overBallLabel: '10.3', commentaryText: 'Crisp four!' },
    ];

    render(
      <LiveScoreboardHeader detail={detail} balls={balls} wsStatus="connected" replayedCount={0} />
    );

    expect(screen.getByText('95/2')).toBeInTheDocument();
    expect(screen.getByText('(10.4 / 20 ov)')).toBeInTheDocument();
    expect(screen.getByText('8.91')).toBeInTheDocument();
    expect(screen.getByText('6')).toBeInTheDocument();
    expect(screen.getByText('4')).toBeInTheDocument();
    expect(screen.getByText('#64')).toBeInTheDocument();
  });
});

describe('LeaderboardView', () => {
  it('renders podium and current user position', () => {
    const data = {
      totalFans: 3,
      podium: [
        { userId: 1, rank: 1, username: 'pro', displayName: 'Priya Nair', totalPoints: 96, correctPredictions: 8, totalPredictions: 11, accuracyPercent: 72.7, isCurrentUser: false },
        { userId: 2, rank: 2, username: 'yorker', displayName: 'Rohan Verma', totalPoints: 83, correctPredictions: 7, totalPredictions: 10, accuracyPercent: 70.0, isCurrentUser: true },
        { userId: 3, rank: 3, username: 'cover', displayName: 'Meera Iyer', totalPoints: 76, correctPredictions: 6, totalPredictions: 9, accuracyPercent: 66.7, isCurrentUser: false },
      ],
      entries: [
        { userId: 1, rank: 1, username: 'pro', displayName: 'Priya Nair', totalPoints: 96, correctPredictions: 8, totalPredictions: 11, accuracyPercent: 72.7, isCurrentUser: false },
        { userId: 2, rank: 2, username: 'yorker', displayName: 'Rohan Verma', totalPoints: 83, correctPredictions: 7, totalPredictions: 10, accuracyPercent: 70.0, isCurrentUser: true },
        { userId: 3, rank: 3, username: 'cover', displayName: 'Meera Iyer', totalPoints: 76, correctPredictions: 6, totalPredictions: 9, accuracyPercent: 66.7, isCurrentUser: false },
      ],
      currentUserRank: { userId: 2, rank: 2, username: 'yorker', displayName: 'Rohan Verma', totalPoints: 83, correctPredictions: 7, totalPredictions: 10, accuracyPercent: 70.0, isCurrentUser: true },
    };

    render(<LeaderboardView data={data} />);

    expect(screen.getAllByText('Priya Nair').length).toBeGreaterThan(0);
    expect(screen.getByText(/Your Current Position/i)).toBeInTheDocument();
    expect(screen.getByText('83 pts')).toBeInTheDocument();
  });
});
