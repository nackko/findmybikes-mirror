/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 10, 2025 by nackko.
 */
module.exports = {
    repositoryUrl: 'ssh://git@gitlab.ludos.city:2201/nackko/findmybikes.git',
    branches: [
        'main',
    ],

    plugins: [
        // 1) Analyze Conventional Commits
        ['@semantic-release/commit-analyzer', {
            preset: 'conventionalcommits'
        }],

        // 2) Generate Markdown release notes
        ['@semantic-release/release-notes-generator', {
            preset: 'conventionalcommits'
        }],

        // 3) Publish a GitLab Release
        ['@semantic-release/gitlab', {
            gitlabUrl: 'https://gitlab.ludos.city',
            gitlabApiPathPrefix: '/api/v4',
            assets: [
                'internal.txt',
            ],
            failOnWarning: false
        }]
    ]
};
