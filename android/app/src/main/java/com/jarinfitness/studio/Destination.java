package com.jarinfitness.studio;

enum Destination {
    MEMBER("Members", "Membership, check-ins and progress", "https://jarin-website.vercel.app/member"),
    EMPLOYEE("Employees", "Staff dashboard and daily operations", "https://jarin-dashboard.vercel.app/"),
    OWNER("Owner", "Owner sign-in and studio administration", "https://jarin-dashboard.vercel.app/"),
    WEBSITE("Visit the website", "Plans, opening hours and trial bookings", "https://jarin-website.vercel.app/");

    final String title;
    final String subtitle;
    final String url;

    Destination(String title, String subtitle, String url) {
        this.title = title;
        this.subtitle = subtitle;
        this.url = url;
    }
}
