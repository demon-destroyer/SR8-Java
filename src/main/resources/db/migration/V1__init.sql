CREATE TABLE tournaments (
                             id BIGINT AUTO_INCREMENT PRIMARY KEY,
                             name VARCHAR(100) NOT NULL,
                             tier VARCHAR(20) NOT NULL
);

CREATE TABLE matches (
                         id BIGINT AUTO_INCREMENT PRIMARY KEY,
                         radiant_team VARCHAR(80) NOT NULL,
                         dire_team VARCHAR(80) NOT NULL,
                         radiant_score INT NOT NULL DEFAULT 0,
                         dire_score INT NOT NULL DEFAULT 0,
                         winner VARCHAR(80) NOT NULL,
                         duration_min INT NOT NULL,
                         radiant_picks VARCHAR(255),
                         dire_picks VARCHAR(255),
                         radiant_bans VARCHAR(255),
                         dire_bans VARCHAR(255),
                         tournament_id BIGINT NOT NULL,
                         CONSTRAINT fk_tournament FOREIGN KEY (tournament_id) REFERENCES tournaments(id)
);

INSERT INTO tournaments (name, tier) VALUES ('The International 2026', 'Tier 1');
INSERT INTO tournaments (name, tier) VALUES ('Riyadh Masters 2026', 'Tier 1');

INSERT INTO matches (radiant_team, dire_team, radiant_score, dire_score, winner, duration_min, radiant_picks, dire_picks, radiant_bans, dire_bans, tournament_id)
VALUES (
           'Team Spirit', 'Gaimin Gladiators', 34, 19, 'Team Spirit', 42,
           'Morphling, Puck, Magnus, Rubick, Clockwerk',
           'Terrorblade, Leshrac, Pangolier, Io, Undying',
           'Chen, Enchantress, Naga Siren, Doom, Mars',
           'Shadow Fiend, Storm Spirit, Tiny, Oracle, Phoenix',
           1
       ),
       (
           'Team Liquid', 'BetBoom Team', 28, 31, 'BetBoom Team', 36,
           'Ursa, Ember Spirit, Beastmaster, Tusk, Lich',
           'Luna, Invoker, Primal Beast, Snapfire, Pugna',
           'Broodmother, Meepo, Huskar, Batrider, Enigma',
           'Lycan, Visage, Nature''s Prophet, Bane, Abaddon',
           2
       );