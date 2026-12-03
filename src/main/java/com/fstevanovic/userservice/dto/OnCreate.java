package com.fstevanovic.userservice.dto;

import jakarta.validation.groups.Default;

/**
 * Validation group for creating a user. It extends {@link Default}, so on create both the
 * "required" rules (this group) and the format rules (default group) apply. On update only the
 * default group runs: every field is optional, but a field that is present must be valid.
 */
public interface OnCreate extends Default {
}
