-- Savings Tracker: sample data for checking the Archive and Statistics screens.
-- DELETES all existing challenges and cells first. Run the four statements one at a time.
-- All grids use the FIXED distribution; taps are at 19:30 Sofia time on the listed days.
--
-- THE HISTORY
--   Sample Goal 1: 10 days, EUR 100 (10 per cell), 01 Oct - 10 Oct, COMPLETED, saved EUR 100 (100%), saved on 8 days, best streak 6
--   Sample Goal 2: 30 days, EUR 300 (10 per cell), 12 Oct - 10 Nov, ABANDONED, saved EUR 120 (40%), saved on 9 days, best streak 9
--   Sample Goal 3: 10 days, EUR 150 (15 per cell), 01 Nov - 10 Nov, ENDED, saved EUR 120 (80%), saved on 8 days, best streak 5
--   Sample Goal 4: 10 days, EUR 50 (5 per cell), 12 Nov - 21 Nov, ABANDONED, saved EUR 0 (0%), saved on 0 days, best streak 0
--   Sample Goal 5: 30 days, EUR 300 (10 per cell), 26 Nov - 25 Dec, ACTIVE, saved EUR 30 (10%), saved on 3 days, best streak 3
--
-- EXPECTED STATISTICS (while Sample Goal 5 is still running)
--   Total saved:      EUR 370 (every challenge counts, including the running one)
--   Best streak:      9 days
--   Avg completion:   55% (finished challenges only: (100 + 40 + 80 + 0) / 4)
--   Trend, oldest first: Sample Goal 1: 100%, 2: 40%, 3: 80%, 4: 0%
--                     (Sample Goal 5 isn't in the trend while it runs; a note under the trend says so)
--
-- EXPECTED HOME (Sample Goal 5): EUR 30 saved of EUR 300, 3 of 30 cells, days left counted to 25 Dec.
--   The streak depends on today's date: "3 day streak" on 28 Nov 2026; later it shows as at risk or 0, as designed.
--
-- NOTE: Sample Goal 5 runs until 25 Dec 2026. If the app is opened after that date, it ends the challenge
--   as "time's up" (10%), and Statistics then shows a 46% average and five trend rows.

-- Statement 1 of 4
DELETE FROM cells;

-- Statement 2 of 4
DELETE FROM challenges;

-- Statement 3 of 4
INSERT INTO challenges (id, goalName, targetAmount, maxPerDay, durationDays, distribution, createdAt, status) VALUES
(1, 'Sample Goal 1', 100, 20, 10, 'FIXED', 1790834400000, 'COMPLETED'),
(2, 'Sample Goal 2', 300, 20, 30, 'FIXED', 1791784800000, 'ABANDONED'),
(3, 'Sample Goal 3', 150, 30, 10, 'FIXED', 1793516400000, 'ENDED'),
(4, 'Sample Goal 4', 50, 10, 10, 'FIXED', 1794466800000, 'ABANDONED'),
(5, 'Sample Goal 5', 300, 20, 30, 'FIXED', 1795676400000, 'ACTIVE');

-- Statement 4 of 4
INSERT INTO cells (challengeId, position, amount, isTapped, changedAt) VALUES
(1, 0, 10, 1, 1790872620000),
(1, 1, 10, 1, 1791217800000),
(1, 2, 10, 1, 1791477000000),
(1, 3, 10, 1, 1790872200000),
(1, 4, 10, 1, 1791563820000),
(1, 5, 10, 1, 1791045000000),
(1, 6, 10, 1, 1791563400000),
(1, 7, 10, 1, 1790958600000),
(1, 8, 10, 1, 1791304200000),
(1, 9, 10, 1, 1791131400000),
(2, 0, 10, 1, 1791909000000),
(2, 1, 10, 1, 1792168200000),
(2, 2, 10, 1, 1792255020000),
(2, 3, 10, 1, 1791822600000),
(2, 4, 10, 1, 1792427400000),
(2, 5, 10, 1, 1791995820000),
(2, 6, 10, 1, 1792341000000),
(2, 7, 10, 1, 1791995400000),
(2, 8, 10, 1, 1792254600000),
(2, 9, 10, 1, 1792081800000),
(2, 10, 10, 0, NULL),
(2, 11, 10, 0, NULL),
(2, 12, 10, 0, NULL),
(2, 13, 10, 1, 1792513800000),
(2, 14, 10, 0, NULL),
(2, 15, 10, 0, NULL),
(2, 16, 10, 0, NULL),
(2, 17, 10, 0, NULL),
(2, 18, 10, 0, NULL),
(2, 19, 10, 0, NULL),
(2, 20, 10, 0, NULL),
(2, 21, 10, 1, 1792514220000),
(2, 22, 10, 0, NULL),
(2, 23, 10, 0, NULL),
(2, 24, 10, 0, NULL),
(2, 25, 10, 0, NULL),
(2, 26, 10, 0, NULL),
(2, 27, 10, 0, NULL),
(2, 28, 10, 0, NULL),
(2, 29, 10, 0, NULL),
(3, 0, 15, 1, 1793640600000),
(3, 1, 15, 1, 1794159000000),
(3, 2, 15, 1, 1794331800000),
(3, 3, 15, 1, 1793554200000),
(3, 4, 15, 0, NULL),
(3, 5, 15, 1, 1793986200000),
(3, 6, 15, 0, NULL),
(3, 7, 15, 1, 1793727000000),
(3, 8, 15, 1, 1794245400000),
(3, 9, 15, 1, 1794072600000),
(4, 0, 5, 0, NULL),
(4, 1, 5, 0, NULL),
(4, 2, 5, 0, NULL),
(4, 3, 5, 0, NULL),
(4, 4, 5, 0, NULL),
(4, 5, 5, 0, NULL),
(4, 6, 5, 0, NULL),
(4, 7, 5, 0, NULL),
(4, 8, 5, 0, NULL),
(4, 9, 5, 0, NULL),
(5, 0, 10, 1, 1795800600000),
(5, 1, 10, 0, NULL),
(5, 2, 10, 0, NULL),
(5, 3, 10, 1, 1795714200000),
(5, 4, 10, 0, NULL),
(5, 5, 10, 0, NULL),
(5, 6, 10, 0, NULL),
(5, 7, 10, 1, 1795887000000),
(5, 8, 10, 0, NULL),
(5, 9, 10, 0, NULL),
(5, 10, 10, 0, NULL),
(5, 11, 10, 0, NULL),
(5, 12, 10, 0, NULL),
(5, 13, 10, 0, NULL),
(5, 14, 10, 0, NULL),
(5, 15, 10, 0, NULL),
(5, 16, 10, 0, NULL),
(5, 17, 10, 0, NULL),
(5, 18, 10, 0, NULL),
(5, 19, 10, 0, NULL),
(5, 20, 10, 0, NULL),
(5, 21, 10, 0, NULL),
(5, 22, 10, 0, NULL),
(5, 23, 10, 0, NULL),
(5, 24, 10, 0, NULL),
(5, 25, 10, 0, NULL),
(5, 26, 10, 0, NULL),
(5, 27, 10, 0, NULL),
(5, 28, 10, 0, NULL),
(5, 29, 10, 0, NULL);
