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

        // 3) Create internal.txt with only current release notes for play store
        ['@semantic-release/exec', {
            prepareCmd: `
                # Create markdown file with just the current release notes
                echo "<%= nextRelease.notes %>" > release-notes.md
                
                # Convert to plain text
                remark -u strip-markdown release-notes.md > internal.txt
                
                # Remove warning emoji and clean up
                sed -i 's/⚠//g' internal.txt
                
                # Notes de version
                # Android
                mkdir -p composeApp/src/main/play/release-notes/fr-CA/
                cp internal.txt composeApp/src/main/play/release-notes/fr-CA/internal.txt
                #iOS
                mkdir -p iosApp/fastlane/metadata/fr-CA/
                cp internal.txt iosApp/fastlane/metadata/fr-CA/release_notes.txt
                
                # release notes
                # Android
                mkdir -p composeApp/src/main/play/release-notes/en-CA/
                cp internal.txt composeApp/src/main/play/release-notes/en-CA/internal.txt
                #iOS
                mkdir -p iosApp/fastlane/metadata/en-CA/
                cp internal.txt iosApp/fastlane/metadata/en-CA/release_notes.txt
                `.trim()
        }],

        // 4) version name and code to environment file
        ['@semantic-release/exec', {
            verifyReleaseCmd : `
                echo VERSION_NAME=<%= nextRelease.version %> >> version.env
                echo VERSION_CODE=$(date +%y%m%d)$(printf '%03d' $CI_PIPELINE_IID) >> version.env
                `.trim()
        }],

        // 5) Publish a GitLab Release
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
